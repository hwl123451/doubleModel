package com.boe.epd.scp.image.engine.util;

import ai.onnxruntime.*;
import cn.hutool.core.io.FileUtil;
import org.opencv.core.*;
import org.opencv.highgui.HighGui;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.opencv.imgproc.Imgproc.INTER_AREA;
import static org.opencv.imgproc.Imgproc.resize;

/**
 * @author 10064858
 * @date 2024/3/12 11:42
 */

@Component
public class SmartImage {
    static {
//        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

//    @Value("${application.image-binary-model}")
//    private String imageBinaryModel;

//    @Value("${application.image-segment-model}")
//    private String imageSegmentModel;

//    @Value("${application.face-detect-model}")
//    private String faceDetectModel;

    private byte[] imageBinaryData;
    private byte[] imageSegmentData;

    @PostConstruct
    void initModel() {
//        imageBinaryData = FileUtil.readBytes(imageBinaryModel);
//        imageSegmentData = FileUtil.readBytes(imageSegmentModel);
    }

    public boolean needDither(BufferedImage src) throws OrtException {
        try (var env = OrtEnvironment.getEnvironment();
             var session = env.createSession(imageBinaryData, new OrtSession.SessionOptions())) {
            BufferedImage image = resizeImage(src);
            int width = image.getWidth();
            int height = image.getHeight();
            float[][][][] input = new float[1][height][width][3];
            int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    int pixel = pixels[i * width + j];
                    input[0][i][j][0] = (pixel >> 16 & 0xff) / 255f;
                    input[0][i][j][1] = (pixel >> 8 & 0xff) / 255f;
                    input[0][i][j][2] = (pixel & 0xff) / 255f;
                }
            }

            try (OnnxTensor t1 = OnnxTensor.createTensor(env, input);
                 OrtSession.Result result = session.run(Map.of("conv2d_input", t1))) {
                OnnxValue onnxValue = result.get(0);
                float[][] value = (float[][]) onnxValue.getValue();
                return value[0][0] > 0.5;
            }
        }
    }

    public BufferedImage segmentImage(BufferedImage src, Color[] palette) throws OrtException {
        //boolean detectedFace = detectedFace(src);
        boolean detectedFace = false;
        if (!detectedFace) {
            return src;
        }
        try (var env = OrtEnvironment.getEnvironment();
             var session = env.createSession(imageSegmentData, new OrtSession.SessionOptions())) {
            int refSize = Math.min(src.getWidth(), src.getHeight());
            BufferedImage image = resizeSrcImage(src, Math.min(800, refSize));
            int width = image.getWidth();
            int height = image.getHeight();
            float[][][][] input = new float[1][3][height][width];
            int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    int pixel = pixels[i * width + j];
                    input[0][0][i][j] = ((pixel >> 16 & 0xff) - 127.5f) / 127.5f;
                    input[0][1][i][j] = ((pixel >> 8 & 0xff) - 127.5f) / 127.5f;
                    input[0][2][i][j] = ((pixel & 0xff) - 127.5f) / 127.5f;
                }
            }

            try (OnnxTensor t1 = OnnxTensor.createTensor(env, input);
                 OrtSession.Result results = session.run(Map.of("input", t1))) {
                OnnxValue onnxValue = results.get(0);
                float[][][][] output = (float[][][][]) (onnxValue.getValue());
                float[][] values = output[0][0];
                long tr = 0;
                long tg = 0;
                long tb = 0;
                long count = 0;
                java.util.List<Integer> rList = new ArrayList<>();
                java.util.List<Integer> gList = new ArrayList<>();
                List<Integer> bList = new ArrayList<>();
                for (int i = 0; i < height; i++) {
                    for (int j = 0; j < width; j++) {
                        if (values[i][j] < 0.5) {
                            int pixel = pixels[i * width + j];
                            int r = pixel >> 16 & 0xff;
                            int g = pixel >> 8 & 0xff;
                            int b = pixel & 0xff;
                            tr += r;
                            tg += g;
                            tb += b;
                            rList.add(r);
                            gList.add(g);
                            bList.add(b);
                            count++;
                        }
                    }
                }

                double rv = variance(rList.stream().mapToInt(Integer::intValue).toArray());
                double gv = variance(gList.stream().mapToInt(Integer::intValue).toArray());
                double bv = variance(bList.stream().mapToInt(Integer::intValue).toArray());

                if (rv + gv + bv > 3000) {
                    return src;
                }

                int r = (int) (tr / count);
                int g = (int) (tg / count);
                int b = (int) (tb / count);
                int[] colors = new int[width * height];
                Color targetColor = new Color(r, g, b);
                Color nearestColor = findNearestColor(new Color(r, g, b), palette);
                for (int i = 0; i < height; i++) {
                    for (int j = 0; j < width; j++) {
                        if (values[i][j] < 0.5) {
                            colors[i * width + j] = pixels[i * width + j];
                            pixels[i * width + j] = nearestColor.getRGB();
                        } else {
                            colors[i * width + j] = targetColor.getRGB();
                        }
                    }
                }
                BufferedImage prueImage = new BufferedImage(width, height, image.getType());
                prueImage.setRGB(0, 0, width, height, colors, 0, width);
                if (grayVariance(prueImage) > 20) {
                    return src;
                }
            }
            image.setRGB(0, 0, width, height, pixels, 0, width);
            return resizeDstImage(image, src.getWidth(), src.getHeight());
        }
    }

//    private boolean detectedFace(BufferedImage image) {
//        Mat face = bufferedImageToMat(image);
//        MatOfRect faceDetections = new MatOfRect();
//        CascadeClassifier classifier = new CascadeClassifier(faceDetectModel);
//        classifier.detectMultiScale(face, faceDetections);
//        return faceDetections.elemSize() > 0;
//    }


    private double grayVariance(BufferedImage src) {
        Mat image = bufferedImageToMat(src);
        Mat grayImage;
        if (image.channels() == 3) {
            grayImage = new Mat();
            Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
        } else {
            grayImage = image;
        }
        MatOfDouble mean = new MatOfDouble(1);
        MatOfDouble stdDev = new MatOfDouble(1);
        Core.meanStdDev(grayImage, mean, stdDev);
        return stdDev.toArray()[0];
    }

    private double variance(int[] numbers) {
        long mean = 0;
        double temp = 0;
        for (int number : numbers) {
            mean += number;
        }
        mean = mean / numbers.length;
        for (int number : numbers) {
            temp += Math.pow(number - mean, 2);
        }
        return temp / numbers.length;
    }


    private Color findNearestColor(Color color, Color[] palette) {
        int minDistanceSquared = Integer.MAX_VALUE;
        int bestIndex = 0;
        for (byte i = 0; i < palette.length; i++) {
            int Rdiff = color.getRed() - palette[i].getRed();
            int Gdiff = color.getGreen() - palette[i].getGreen();
            int Bdiff = color.getBlue() - palette[i].getBlue();
            int distanceSquared = Rdiff * Rdiff + Gdiff * Gdiff + Bdiff * Bdiff;
            if (distanceSquared < minDistanceSquared) {
                minDistanceSquared = distanceSquared;
                bestIndex = i;
            }
        }
        return palette[bestIndex];
    }

    private double[] getScaleFactor(int im_h, int im_w, int ref_size) {
        double im_rh, im_rw;
        double x_scale_factor, y_scale_factor;

        if (Math.max(im_h, im_w) < ref_size || Math.min(im_h, im_w) > ref_size) {
            if (im_w >= im_h) {
                im_rh = ref_size;
                im_rw = Math.floor(im_w / (double) im_h * ref_size);
            } else {
                im_rw = ref_size;
                im_rh = Math.floor(im_h / (double) im_w * ref_size);
            }
        } else {
            im_rh = im_h;
            im_rw = im_w;
        }

        // Ensure the new dimensions are multiples of 32
        im_rw = Math.floor(im_rw / 32) * 32;
        im_rh = Math.floor(im_rh / 32) * 32;

        x_scale_factor = im_rw / im_w;
        y_scale_factor = im_rh / im_h;

        return new double[]{x_scale_factor, y_scale_factor};
    }

    private BufferedImage resizeSrcImage(BufferedImage originalImage, int size) {
        Mat mat = bufferedImageToMat(originalImage);
        Mat dmat = new Mat();
        double[] scaleFactor = getScaleFactor(originalImage.getHeight(), originalImage.getWidth(), size);
        resize(mat, dmat, new Size(), scaleFactor[0], scaleFactor[1], INTER_AREA);
        return toBufferedImage(dmat);
    }

    private BufferedImage resizeDstImage(BufferedImage originalImage, int width, int height) {
        Mat mat = bufferedImageToMat(originalImage);
        Mat dmat = new Mat();
        resize(mat, dmat, new Size(width, height), INTER_AREA);
        return toBufferedImage(dmat);
    }

    private Mat bufferedImageToMat(BufferedImage sourceImg) {
        DataBuffer dataBuffer = sourceImg.getRaster().getDataBuffer();
        byte[] imgPixels = null;
        Mat imgMat = null;
        int width = sourceImg.getWidth();
        int height = sourceImg.getHeight();
        if (dataBuffer instanceof DataBufferByte) {
            imgPixels = ((DataBufferByte) dataBuffer).getData();
        }
        if (dataBuffer instanceof DataBufferInt) {
            int byteSize = width * height;
            imgPixels = new byte[byteSize * 3];
            int[] imgIntegerPixels = ((DataBufferInt) dataBuffer).getData();
            for (int p = 0; p < byteSize; p++) {
                imgPixels[p * 3 + 2] = (byte) ((imgIntegerPixels[p] & 0x00FF0000) >> 16);
                imgPixels[p * 3 + 1] = (byte) ((imgIntegerPixels[p] & 0x0000FF00) >> 8);
                imgPixels[p * 3] = (byte) (imgIntegerPixels[p] & 0x000000FF);
            }
        }

        if (imgPixels != null) {
            imgMat = new Mat(height, width, CvType.CV_8UC3);
            imgMat.put(0, 0, imgPixels);
        }
        return imgMat;
    }

    private BufferedImage toBufferedImage(Mat matrix) {
        return (BufferedImage) HighGui.toBufferedImage(matrix);
    }

    private BufferedImage resizeImage(BufferedImage image) {
        BufferedImage bufferedImage = new BufferedImage(160, 160, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = bufferedImage.getGraphics();
        graphics.drawImage(image, 0, 0, 160, 160, null);
        graphics.dispose();
        return bufferedImage;
    }
}
