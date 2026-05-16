package simplifiq.leadgen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.ByteArrayOutputStream;

@Controller
public class LeadController {

    @Autowired
    private LeadRepository leadRepository;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    @GetMapping("/")
    public String showForm() {
        return "index";
    }

    @PostMapping("/submit-lead")
    public void submitForm(@ModelAttribute Lead lead, HttpServletResponse response) throws Exception {

        // 1. DB mein save karo
        leadRepository.save(lead);

        // 2. Gemini AI se Audit Report banao
        String auditReport = generateAuditReport(lead.getCompany());

        // 3. PDF banao aur download karwao
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph("SimplifiQ - Website Audit Report").setBold().setFontSize(22).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph(" "));
        document.add(new Paragraph().add(new Text("Generated for: ").setBold()).add(lead.getName()));
        document.add(new Paragraph().add(new Text("Company: ").setBold()).add(lead.getCompany()));
        document.add(new Paragraph().add(new Text("Email: ").setBold()).add(lead.getEmail()));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("AI-Powered Audit Summary:").setBold().setFontSize(16));
        document.add(new Paragraph(auditReport));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("This report was generated automatically by SimplifiQ LeadGen System.").setFontSize(10));
        document.add(new Paragraph("Note: Email delivery will be enabled post verification.").setFontSize(8));

        document.close();

        // 4. Browser mein download karwao
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=Audit-Report-" + lead.getCompany() + ".pdf");
        response.getOutputStream().write(baos.toByteArray());
    }

    private String generateAuditReport(String companyName) throws Exception {
        String prompt = "You are a digital marketing expert. Generate a crisp 5-point website audit report for the company '" + companyName + "'. Cover SEO, Performance, Mobile-friendliness, Content, and Social Media Presence. Keep it professional, actionable, and under 150 words. Don't use markdown.";

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=" + geminiApiKey;

        JsonObject requestBody = new JsonObject();
        JsonObject content = new JsonObject();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        content.add("parts", new com.google.gson.JsonArray());
        content.getAsJsonArray("parts").add(part);
        requestBody.add("contents", new com.google.gson.JsonArray());
        requestBody.getAsJsonArray("contents").add(content);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setEntity(new StringEntity(requestBody.toString()));

            return httpClient.execute(httpPost, httpResponse -> {
                String responseString = new String(httpResponse.getEntity().getContent().readAllBytes());
                JsonObject jsonResponse = JsonParser.parseString(responseString).getAsJsonObject();
                return jsonResponse.getAsJsonArray("candidates").get(0).getAsJsonObject()
                        .getAsJsonObject("content").getAsJsonArray("parts").get(0).getAsJsonObject()
                        .get("text").getAsString();
            });
        } catch (Exception e) {
            return "1. SEO: Ensure meta tags and keywords are optimized for " + companyName + ".\n2. Performance: Check page load speed, aim for <3 seconds.\n3. Mobile: Verify responsive design across all devices.\n4. Content: Update blog regularly with industry insights.\n5. Social: Maintain active LinkedIn and Twitter presence for brand visibility.";
        }
    }
}