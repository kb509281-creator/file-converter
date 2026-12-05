package com.example.converter.parser;

import com.example.converter.utils.ConversionException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter: reads XML with the standard Java DOM parser.
 *
 * <p>Rules used to build the tree:
 * <ul>
 *   <li>the whole document becomes {@code {rootName: content}};</li>
 *   <li>an element with only text becomes a string (an empty element becomes an empty string);</li>
 *   <li>an element with child elements becomes an object; repeated children become a list;</li>
 *   <li>attributes are stored under the key {@code @name}, text next to children under {@code #text}.</li>
 * </ul>
 */
public class DomXmlParser implements Parser {

    @Override
    public Object parse(String content) {
        if (content.isBlank()) {
            throw new ConversionException("The XML file is empty.");
        }
        try {
            DocumentBuilder builder = createBuilder();
            Document document = builder.parse(new InputSource(new StringReader(content)));
            Element root = document.getDocumentElement();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put(root.getTagName(), convertElement(root));
            return result;
        } catch (SAXParseException e) {
            throw new ConversionException("The XML file is not valid (line " + e.getLineNumber()
                    + ", column " + e.getColumnNumber() + "). Check that every tag is closed. Details: "
                    + e.getMessage(), e);
        } catch (SAXException | IOException | ParserConfigurationException e) {
            throw new ConversionException("The XML file could not be read: " + e.getMessage(), e);
        }
    }

    private DocumentBuilder createBuilder() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        // protection against XML External Entity (XXE) attacks
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new StrictErrorHandler());
        return builder;
    }

    private Object convertElement(Element element) {
        Map<String, Object> attributes = readAttributes(element);
        List<Element> children = childElements(element);
        String text = directText(element).trim();

        if (children.isEmpty()) {
            if (attributes.isEmpty()) {
                return text;
            }
            Map<String, Object> map = new LinkedHashMap<>(attributes);
            if (!text.isEmpty()) {
                map.put("#text", text);
            }
            return map;
        }

        Map<String, Object> map = new LinkedHashMap<>(attributes);
        for (Element child : children) {
            addValue(map, child.getTagName(), convertElement(child));
        }
        if (!text.isEmpty()) {
            map.put("#text", text);
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    private void addValue(Map<String, Object> map, String key, Object value) {
        if (!map.containsKey(key)) {
            map.put(key, value);
            return;
        }
        Object existing = map.get(key);
        // a converted element is never a List, so a List here means "repeated element"
        if (existing instanceof List<?>) {
            ((List<Object>) existing).add(value);
        } else {
            List<Object> list = new ArrayList<>();
            list.add(existing);
            list.add(value);
            map.put(key, list);
        }
    }

    private Map<String, Object> readAttributes(Element element) {
        Map<String, Object> attributes = new LinkedHashMap<>();
        NamedNodeMap nodes = element.getAttributes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node attribute = nodes.item(i);
            attributes.put("@" + attribute.getNodeName(), attribute.getNodeValue());
        }
        return attributes;
    }

    private List<Element> childElements(Element element) {
        List<Element> result = new ArrayList<>();
        NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                result.add((Element) node);
            }
        }
        return result;
    }

    private String directText(Element element) {
        StringBuilder text = new StringBuilder();
        NodeList nodes = element.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.TEXT_NODE || node.getNodeType() == Node.CDATA_SECTION_NODE) {
                text.append(node.getNodeValue());
            }
        }
        return text.toString();
    }

    /** Makes the parser throw instead of printing warnings to the console. */
    private static final class StrictErrorHandler implements ErrorHandler {
        @Override
        public void warning(SAXParseException exception) {
            // warnings are ignored
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }
    }
}
