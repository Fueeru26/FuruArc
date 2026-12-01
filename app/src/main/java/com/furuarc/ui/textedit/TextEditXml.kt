package com.furuarc.ui.textedit

// ======================= collapsible sections (hide / unhide) =======================

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.furuarc.i18n.TextEditStr

/** null if the XML is well-formed; otherwise an error message with line and column. */
internal fun checkXml(text: String, te: TextEditStr): String? = try {
    val parser = android.util.Xml.newPullParser()
    parser.setInput(java.io.StringReader(text))
    while (parser.next() != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) { }
    null
} catch (e: org.xmlpull.v1.XmlPullParserException) {
    te.xmlBad(e.lineNumber, e.columnNumber, (e.message ?: "").substringBefore(" (position").substringBefore(" @"))
} catch (e: Exception) {
    te.xmlBad(0, 0, e.message ?: "")
}

/** Pretty-print XML (2-space indentation). Pair (result, error). Documents with a DOCTYPE are not reformatted to avoid data loss. */
internal fun tidyXml(text: String, te: TextEditStr): Pair<String?, String?> {
    if (text.contains("<!DOCTYPE")) return Pair(null, te.xmlTidyDoctype)
    return try {
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(org.xml.sax.InputSource(java.io.StringReader(text)))
        stripBlank(doc.documentElement)
        val tf = javax.xml.transform.TransformerFactory.newInstance().newTransformer()
        tf.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes")
        tf.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2")
        tf.setOutputProperty(javax.xml.transform.OutputKeys.OMIT_XML_DECLARATION, "yes")
        val sw = java.io.StringWriter()
        tf.transform(javax.xml.transform.dom.DOMSource(doc), javax.xml.transform.stream.StreamResult(sw))
        val decl = Regex("^\\s*<\\?xml[^>]*\\?>").find(text)?.value?.trim()
        val body = sw.toString().trim()
        Pair((if (decl != null) decl + "\n" else "") + body + "\n", null)
    } catch (e: Exception) {
        Pair(null, te.xmlTidyFail(e.message ?: e.javaClass.simpleName))
    }
}

private fun stripBlank(el: org.w3c.dom.Node) {
    val kids = el.childNodes
    var mixed = false
    for (i in 0 until kids.length) {
        val k = kids.item(i)
        if (k.nodeType == org.w3c.dom.Node.TEXT_NODE && (k.nodeValue ?: "").isNotBlank()) mixed = true
    }
    if (!mixed) {
        var i = kids.length - 1
        while (i >= 0) {
            val k = kids.item(i)
            if (k.nodeType == org.w3c.dom.Node.TEXT_NODE) el.removeChild(k)
            i--
        }
    }
    for (i in 0 until el.childNodes.length) {
        val k = el.childNodes.item(i)
        if (k.nodeType == org.w3c.dom.Node.ELEMENT_NODE) stripBlank(k)
    }
}
