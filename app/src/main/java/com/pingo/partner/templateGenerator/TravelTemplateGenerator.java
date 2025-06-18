package com.pingo.partner.templateGenerator;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TravelTemplateGenerator {

    public TravelTemplateGenerator(Context context) {
    }

    public static class ScheduleItem {
        public String timeText;
        public String messageText;

        public ScheduleItem(String timeText, String messageText) {
            this.timeText = timeText;
            this.messageText = messageText;
        }
    }

    public static class DayContent {
        public Bitmap image;
        public String dayText;
        public List<ScheduleItem> scheduleList;

        public DayContent(Bitmap image, String dayText, List<ScheduleItem> scheduleList) {
            this.image = image;
            this.dayText = dayText;
            this.scheduleList = scheduleList;
        }
    }

    public static class TemplateData {
        public String destination;
        public String duration;
        public String date;
        public String departure;
        public List<DayContent> contentList;

        public TemplateData(String destination, String duration, String date, String departure, List<DayContent> contentList) {
            this.destination = destination;
            this.duration = duration;
            this.date = date;
            this.departure = departure;
            this.contentList = contentList;
        }
    }

    public static class ResultData {
        public List<Bitmap> pages;
        public File pdfFile;
    }

    public static ResultData generateTemplates(Context context, TemplateData data, Bitmap baseTemplate) throws IOException {
        int maxItemsPerPage = 3;
        int pageCount = (int) Math.ceil(data.contentList.size() / (float) maxItemsPerPage);

        List<Bitmap> outputPages = new ArrayList<>();

        for (int i = 0; i < pageCount; i++) {
            Bitmap page = baseTemplate.copy(Bitmap.Config.ARGB_8888, true);
            Canvas canvas = new Canvas(page);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(Color.BLACK);
            paint.setTextSize(32);


            int itemHeight = 650;
            int itemsOnThisPage = Math.min(maxItemsPerPage, data.contentList.size() - i * maxItemsPerPage);

// Start from vertical center and shift upward by half total item height
            int contentTotalHeight = itemsOnThisPage * itemHeight;
            int yOffset = (canvas.getHeight() - contentTotalHeight) / 2 + 300;

            drawHeader(canvas, paint, data, yOffset);

            // to increase the space between header and base content
            yOffset += 200;

            for (int j = 0; j < maxItemsPerPage; j++) {
                int index = i * maxItemsPerPage + j;
                if (index >= data.contentList.size()) break;
                drawDayContent(canvas, paint, data.contentList.get(index), yOffset);
                yOffset += itemHeight;
            }
            outputPages.add(page);
        }

        File pdfFile = createPdfFromBitmaps(context, outputPages);

        ResultData result = new ResultData();
        result.pages = outputPages;
        result.pdfFile = pdfFile;
        return result;
    }

    /*private static void drawHeader(Canvas canvas, Paint paint, TemplateData data, int yOffset) {
        paint.setTextSize(36);
        int headerSpacing = 80;

        // Position the header above the content
        int baseY = yOffset - headerSpacing;

        canvas.drawText("Destination: " + data.destination, 50, baseY - 40, paint);
        canvas.drawText("Duration: " + data.duration, 600, baseY - 40, paint);
        canvas.drawText("Date: " + data.date, 50, baseY, paint);
        canvas.drawText("Departure: " + data.departure, 600, baseY, paint);
    }*/

    private static void drawHeader(Canvas canvas, Paint paint, TemplateData data, int yOffset) {
        int textSize = 70;            // Text size for both labels and values
        int lineSpacing = textSize + 20; // Vertical space between lines
        int labelSpacing = 30;        // Horizontal space between label and value text
        int sideMargin = 100;         // Horizontal margin from canvas edge (left/right padding)

        Paint boldPaint = new Paint(paint);
        boldPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        paint.setTextSize(textSize);
        boldPaint.setTextSize(textSize);

        int canvasWidth = canvas.getWidth();
        int halfWidth = canvasWidth / 2;

        int baseY = yOffset - 2 * lineSpacing;

        // Row 1 - Left Side
        int row1X = sideMargin;  // Added left margin
        int row1Y = baseY;

        row1Y = drawWrappedText(canvas, "Destination: ", data.destination, row1X, row1Y,
                halfWidth - sideMargin - 50, boldPaint, paint, lineSpacing);

        row1Y = drawWrappedText(canvas, "Duration: ", data.duration, row1X, row1Y + 10,
                halfWidth - sideMargin - 50, boldPaint, paint, lineSpacing);

        // Row 2 - Right Side
        int row2X = halfWidth + sideMargin; // Right half with same margin
        int row2Y = baseY;

        row2Y = drawWrappedText(canvas, "Date: ", data.date, row2X, row2Y,
                halfWidth - sideMargin - 50, boldPaint, paint, lineSpacing);

        drawWrappedText(canvas, "Departure: ", data.departure, row2X, row2Y + 10,
                halfWidth - sideMargin - 50, boldPaint, paint, lineSpacing);
    }


    private static int drawWrappedText(Canvas canvas, String label, String value, int x, int y, int maxWidth, Paint labelPaint, Paint valuePaint, int lineSpacing) {
        // Measure full label+value length
        String fullText = label + value;
        float textWidth = valuePaint.measureText(fullText);

        if (textWidth <= maxWidth) {
            canvas.drawText(label, x, y, labelPaint);
            canvas.drawText(value, x + labelPaint.measureText(label), y, valuePaint);
            return y + lineSpacing;
        } else {
            // Draw label on its own line
            canvas.drawText(label, x, y, labelPaint);

            // Wrap value text manually
            List<String> lines = breakTextIntoLines(value, valuePaint, maxWidth);
            int offsetY = y + lineSpacing;

            for (String line : lines) {
                canvas.drawText(line, x, offsetY, valuePaint);
                offsetY += lineSpacing;
            }
            return offsetY;
        }
    }

    private static List<String> breakTextIntoLines(String text, Paint paint, int maxWidth) {
        List<String> lines = new ArrayList<>();
        int start = 0;
        int end = paint.breakText(text, true, maxWidth, null);

        while (start < text.length()) {
            lines.add(text.substring(start, start + end));
            start += end;
            end = paint.breakText(text, start, text.length(), true, maxWidth, null);
            if (end == 0) break; // safety check
        }
        return lines;
    }


    private static void drawDayContent(Canvas canvas, Paint paint, DayContent content, int yOffset) {
        // === Adjustable Values ===
        int imageWidth = 800;             // Width of the image
        int imageHeight = 800;            // Height of the image
        int imageMarginLeft = 100;        // Image left margin
        int textStartX = imageMarginLeft + imageWidth + 60;  // Text starts to the right of image

        int dayTextSize = 80;             // Size of "Day X"
        int timeTextSize = 60;            // Size of time text
        int messageTextSize = 60;         // Size of message text
        int lineSpacing = messageTextSize + 40;  // Vertical spacing between lines
        int messageOffsetX = 400;         // Horizontal gap between time and message

        // === Draw Image on Left ===
        Rect imageRect = new Rect(
                imageMarginLeft,
                yOffset-200,
                imageMarginLeft + imageWidth,
                yOffset - 200 + imageHeight
        );
        canvas.drawBitmap(content.image, null, imageRect, paint);

        // === Draw Day Header ===
        int currentY = yOffset + 40; // Initial Y-offset for text
        paint.setTextSize(dayTextSize);
        canvas.drawText(content.dayText, textStartX, currentY, paint);

        // === Draw Schedule Items ===
        currentY += dayTextSize + 40; // Leave space after day title

        for (ScheduleItem item : content.scheduleList) {
            paint.setTextSize(timeTextSize);
            canvas.drawText(item.timeText, textStartX, currentY, paint);

            paint.setTextSize(messageTextSize);
            canvas.drawText(item.messageText, textStartX + messageOffsetX, currentY, paint);

            currentY += lineSpacing;
        }
    }



    private static File createPdfFromBitmaps(Context context, List<Bitmap> pages) throws IOException {
        PdfDocument document = new PdfDocument();
        for (int i = 0; i < pages.size(); i++) {
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pages.get(i).getWidth(), pages.get(i).getHeight(), i + 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            page.getCanvas().drawBitmap(pages.get(i), 0, 0, null);
            document.finishPage(page);
        }
        File file = new File(context.getCacheDir(), "travel_itinerary.pdf");
        FileOutputStream out = new FileOutputStream(file);
        document.writeTo(out);
        document.close();
        out.close();
        return file;
    }

    public static void sharePdf(Context context, File pdfFile) {
        if (pdfFile != null && pdfFile.exists()) {
            Uri uri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".provider", // make sure this matches your manifest
                    pdfFile
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(shareIntent, "Share Itinerary PDF"));
        } else {
            Toast.makeText(context, "PDF file not found!", Toast.LENGTH_SHORT).show();
        }
    }

}
