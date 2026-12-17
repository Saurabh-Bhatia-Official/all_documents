package com.complexinnovators.udgms.renderer.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** Renders the neutral M09 render model as a self-contained, escaped HTML document. */
@Service
public class HtmlDocumentRenderer {

    public String render(JsonNode renderModel, String language) {
        JsonNode layout = renderModel != null && renderModel.has("layout")
                ? renderModel.path("layout") : renderModel;
        String lang = language == null || language.isBlank() ? "en" : escape(language);
        StringBuilder html = new StringBuilder(1024);
        html.append("<!doctype html><html lang=\"").append(lang)
                .append("\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                .append("<title>Generated document</title><style>")
                .append("body{font-family:Arial,sans-serif;color:#1f2937;line-height:1.5;max-width:850px;margin:40px auto;padding:0 24px}")
                .append("table{border-collapse:collapse;width:100%;margin:1rem 0}th,td{border:1px solid #9ca3af;padding:.5rem;text-align:left}h1,h2,h3{line-height:1.2}.page-break{break-before:page}")
                .append("</style></head><body>");
        JsonNode body = layout == null ? null : layout.path("body");
        if (body != null && body.isArray()) {
            for (JsonNode component : body) appendComponent(html, component);
        }
        html.append("</body></html>");
        return html.toString();
    }

    private void appendComponent(StringBuilder out, JsonNode node) {
        if (node == null || !node.isObject()) return;
        String type = node.path("type").asText("").toLowerCase(Locale.ROOT);
        String text = escape(node.path("text").asText(""));
        switch (type) {
            case "heading" -> {
                int level = Math.max(1, Math.min(6, node.path("level").asInt(1)));
                out.append("<h").append(level).append(">").append(text).append("</h").append(level).append(">");
            }
            case "paragraph", "text" -> out.append("<p>").append(text).append("</p>");
            case "section" -> {
                out.append("<section>");
                JsonNode children = node.path("children");
                if (children.isArray()) for (JsonNode child : children) appendComponent(out, child);
                out.append("</section>");
            }
            case "repeatingtable", "table" -> appendTable(out, node);
            case "pagebreak" -> out.append("<div class=\"page-break\" aria-hidden=\"true\"></div>");
            case "signatureblock" -> out.append("<p class=\"signature\">____________________________</p>");
            case "pagenumber" -> out.append("<span class=\"page-number\"></span>");
            // Images and QR codes need an asset/verification resolver and are intentionally omitted
            // until those contracts are available; never emit untrusted URL attributes here.
            default -> { }
        }
    }

    private void appendTable(StringBuilder out, JsonNode node) {
        JsonNode rows = node.path("renderedRows");
        if (!rows.isArray() || rows.isEmpty()) return;
        out.append("<table><tbody>");
        for (JsonNode row : rows) {
            out.append("<tr>");
            row.fields().forEachRemaining(cell -> out.append("<td>")
                    .append(escape(cell.getValue().asText(""))).append("</td>"));
            out.append("</tr>");
        }
        out.append("</tbody></table>");
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
