package com.example.converter.generator;

import com.example.converter.utils.ConversionException;
import com.example.converter.utils.TreeUtils;
import com.example.converter.utils.XmlNames;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

/**
 * Adapter: writes indented XML with the standard Java DOM API.
 *
 * <p>Rules used to build the document:
 * <ul>
 *   <li>an object with exactly one key (that is not a list) gives the root element, e.g.
 *       {@code {"person": {...}}} becomes {@code <person>...</person>};
 *       in all other cases the root element is called {@code root};</li>
 *   <li>a list inside an object gives repeated elements with the name of the key;</li>
 *   <li>a list at the top level (for example rows from a CSV file) gives {@code <item>} elements;</li>
 *   <li>keys starting with {@code @} become attributes, the key {@code #text} becomes the element text;</li>
 *   <li>keys that are not valid XML names get invalid characters replaced with "_".</li>
 * </ul>
 */
public class DomXmlGenerator implements Generator {

    private static final String DEFAULT_ROOT = "root";
    private static final String ITEM = "item";

    @Override
    public String generate(Object data) {
        try {
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            document.setXmlStandalone(true);
            document.appendChild(buildRoot(document, data));
            return serialize(document);
        } catch (ParserConfigurationException | TransformerException e) {
            throw new ConversionException("Could not create the XML: " + e.getMessage(), e);
        }
    }

    private Element buildRoot(Document document, Object data) {
        if (data instanceof Map<?, ?> map && map.size() == 1) {
            Map.Entry<?, ?> entry = map.entrySet().iterator().next();
            String key = String.valueOf(entry.getKey());
            Object value = entry.getValue();
            if (!(value instanceof List) && !isSpecialKey(key)) {
                Element root = document.createElement(XmlNames.sanitize(key));
                fill(document, root, value);
                return root;
            }
        }

        Element root = document.createElement(DEFAULT_ROOT);
        if (data instanceof List<?> list) {
            for (Object item : list) {
                append(document, root, ITEM, item);
            }
        } else {
            fill(document, root, data);
        }
        return root;
    }

    /** Puts the value inside the element: child elements, attributes or text. */
    private void fill(Document document, Element element, Object value) {
        if (value instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                String key = String.valueOf(entry.getKey());
                Object child = entry.getValue();
                if (key.startsWith("@") && key.length() > 1 && isScalar(child)) {
                    element.setAttribute(XmlNames.sanitize(key.substring(1)), TreeUtils.scalarToString(child));
                } else if (key.equals("#text") && isScalar(child)) {
                    element.appendChild(document.createTextNode(TreeUtils.scalarToString(child)));
                } else {
                    append(document, element, key, child);
                }
            }
        } else if (value instanceof List<?> list) {
            for (Object item : list) {
                append(document, element, ITEM, item);
            }
        } else if (value != null) {
            element.appendChild(document.createTextNode(TreeUtils.scalarToString(value)));
        }
    }

    /** Adds a child element; a list gives one element per item. */
    private void append(Document document, Element parent, String name, Object value) {
        if (value instanceof List<?> list) {
            for (Object item : list) {
                append(document, parent, name, item);
            }
            return;
        }
        Element child = document.createElement(XmlNames.sanitize(name));
        parent.appendChild(child);
        fill(document, child, value);
    }

    private boolean isSpecialKey(String key) {
        return key.startsWith("@") || key.equals("#text");
    }

    private boolean isScalar(Object value) {
        return !(value instanceof Map) && !(value instanceof List);
    }

    private String serialize(Document document) throws TransformerException {
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        try {
            // keeps the XML declaration on its own line (property of the JDK transformer)
            transformer.setOutputProperty("http://www.oracle.com/xml/is-standalone", "yes");
        } catch (IllegalArgumentException e) {
            // another transformer implementation: the property is not needed there
        }

        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));
        String xml = writer.toString();
        return xml.endsWith("\n") ? xml : xml + "\n";
    }
}
