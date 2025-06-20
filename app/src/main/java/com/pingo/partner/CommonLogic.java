package com.pingo.partner;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public interface CommonLogic {


    // to get compress image response.
    public static class CompressedImageResult {
        public Bitmap bitmap;
        public File file;
        public String base64;

        public CompressedImageResult(Bitmap bitmap, File file, String base64) {
            this.bitmap = bitmap;
            this.file = file;
            this.base64 = base64;
        }
    }

    public static CompressedImageResult compressImage(File originalFile, long maxSizeInBytes, String outputFileName) {
        try {
            // If original image is already smaller, return as is
            if (originalFile.length() <= maxSizeInBytes) {
                Bitmap bitmap = BitmapFactory.decodeFile(originalFile.getAbsolutePath());
                String base64 = Base64.encodeToString(readFileAsByteArray(originalFile.getAbsolutePath()), Base64.NO_WRAP);
                return new CompressedImageResult(bitmap, originalFile, base64);
            }

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(originalFile.getAbsolutePath(), options);

            // Handle orientation
            ExifInterface exif = new ExifInterface(originalFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix matrix = new Matrix();

            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(270);
                    break;
            }

            if (!matrix.isIdentity()) {
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }

            int quality = 100;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);

            // Reduce quality loop
            while (baos.toByteArray().length > maxSizeInBytes && quality > 10) {
                baos.reset();
                quality -= 5;
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            }

            // If quality isn't enough, try reducing dimensions
            if (baos.toByteArray().length > maxSizeInBytes) {
                int width = bitmap.getWidth();
                int height = bitmap.getHeight();
                while (baos.toByteArray().length > maxSizeInBytes && width > 200 && height > 200) {
                    width *= 0.9;
                    height *= 0.9;
                    bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
                    baos.reset();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
                }
            }

            // Save to file
            File outputFile = new File(originalFile.getParent(), outputFileName);
            FileOutputStream fos = new FileOutputStream(outputFile);
            fos.write(baos.toByteArray());
            fos.flush();
            fos.close();

            // Convert to Base64
            String base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);

            return new CompressedImageResult(bitmap, outputFile, base64);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static byte[] readFileAsByteArray(String filePath) throws IOException {
        File file = new File(filePath);
        FileInputStream fis = new FileInputStream(file);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = fis.read(buffer)) != -1) {
            bos.write(buffer, 0, bytesRead);
        }
        fis.close();
        return bos.toByteArray();
    }



}
