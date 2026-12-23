package rentalkamera.util;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ekspor PDF sederhana (A4 monospace) tanpa library eksternal untuk Laporan L1 dan L2.
 */
public final class SimplePdfExporter {

    private SimplePdfExporter() {
    }

    public static void exportTextToPdf(String title, String content, String outputPath) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(title);
        lines.add("=".repeat(Math.min(78, Math.max(20, title.length()))));
        lines.add("");
        for (String line : content.replace("\r", "").split("\n")) {
            lines.add(line);
        }

        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 10 Tf\n40 800 Td\n13 TL\n");
        for (int i = 0; i < Math.min(lines.size(), 58); i++) {
            stream.append("(").append(escapePdf(lines.get(i))).append(") Tj T*\n");
        }
        stream.append("ET\n");
        byte[] contentBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(pdf, "%PDF-1.4\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        offsets.add(pdf.size());
        writeAscii(pdf, "5 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
        pdf.write(contentBytes);
        writeAscii(pdf, "endstream\nendobj\n");

        int xrefPos = pdf.size();
        writeAscii(pdf, "xref\n0 " + (offsets.size() + 1) + "\n");
        writeAscii(pdf, "0000000000 65535 f \n");
        for (int off : offsets) {
            writeAscii(pdf, String.format("%010d 00000 n \n", off));
        }
        writeAscii(pdf, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\n");
        writeAscii(pdf, "startxref\n" + xrefPos + "\n%%EOF\n");

        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            pdf.writeTo(fos);
        }
    }

    private static String escapePdf(String s) {
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
