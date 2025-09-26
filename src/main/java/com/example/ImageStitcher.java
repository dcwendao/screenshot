package com.example;

import org.opencv.core.*;
import org.opencv.features2d.*;
import org.opencv.calib3d.Calib3d;
import java.util.*;

/**
 * <p>图像拼接</p>
 *
 * @author dc
 * @date 2025-09-25
 **/
public class ImageStitcher {

    /**
     * 主拼接方法（去除重复部分）
     */
    public static Mat stitchImages(List<Mat> images) {
        if (images == null || images.isEmpty())  {
            throw new IllegalArgumentException("图像列表不能为空");
        }

        // 第一张图像作为基准 
        Mat result = images.get(0).clone();

        // 遍历后续图像进行拼接
        for (int i = 1; i < images.size();  i++) {
            Mat nextImage = images.get(i);

            // 1. 检测重叠区域
            OverlapInfo overlap = findOverlapRegion(result, nextImage);

            // 2. 智能裁剪和拼接
            if (overlap.height  > 0) {
                // 裁剪掉重叠部分 
                Rect roi = new Rect(0, overlap.y + overlap.height,
                        nextImage.cols(),
                        nextImage.rows()  - overlap.height);
                Mat nonOverlapPart = new Mat(nextImage, roi);

                // 垂直拼接 
                Core.vconcat(Arrays.asList(result,  nonOverlapPart), result);
            } else {
                // 无重叠部分时直接拼接 
                Core.vconcat(Arrays.asList(result,  nextImage), result);
            }
        }

        return result;
    }

    /**
     * 检测两张图像的重叠区域
     */
    public static OverlapInfo findOverlapRegion(Mat img1, Mat img2) {
        // 使用ORB特征检测器（效率与精度平衡）
        ORB orb = ORB.create();

        // 检测特征点和描述符 
        MatOfKeyPoint keypoints1 = new MatOfKeyPoint();
        MatOfKeyPoint keypoints2 = new MatOfKeyPoint();
        Mat descriptors1 = new Mat();
        Mat descriptors2 = new Mat();

        orb.detectAndCompute(img1,  new Mat(), keypoints1, descriptors1);
        orb.detectAndCompute(img2,  new Mat(), keypoints2, descriptors2);

        // 特征匹配 
        DescriptorMatcher matcher = DescriptorMatcher.create(
                DescriptorMatcher.BRUTEFORCE_HAMMING);
        MatOfDMatch matches = new MatOfDMatch();
        matcher.match(descriptors1,  descriptors2, matches);

        // 筛选优质匹配点 
        List<DMatch> matchList = matches.toList();
        double minDist = Double.MAX_VALUE;
        for (DMatch match : matchList) {
            minDist = Math.min(minDist,  match.distance);
        }

        List<DMatch> goodMatches = new ArrayList<>();
        for (DMatch match : matchList) {
            if (match.distance  < Math.max(2  * minDist, 30.0)) {
                goodMatches.add(match);
            }
        }

        // 计算重叠区域 
        if (goodMatches.size() < 10) {
            return new OverlapInfo(0, 0, 0); // 特征点不足，视为无重叠 
        }

        // 提取匹配点坐标
        List<Point> pts1 = new ArrayList<>();
        List<Point> pts2 = new ArrayList<>();
        for (DMatch match : goodMatches) {
            pts1.add(keypoints1.toList().get(match.queryIdx).pt);
            pts2.add(keypoints2.toList().get(match.trainIdx).pt);
        }

        // 计算单应性矩阵
        Mat homography = Calib3d.findHomography(
                new MatOfPoint2f(pts2.toArray(new  Point[0])),
                new MatOfPoint2f(pts1.toArray(new  Point[0])),
                Calib3d.RANSAC, 3);

        // 计算重叠高度 
        return calculateOverlapHeight(homography, img1.rows(),  img2.rows());
    }

    /**
     * 计算重叠高度
     */
    private static OverlapInfo calculateOverlapHeight(Mat homography, int height1, int height2) {
        if (homography.empty())  {
            return new OverlapInfo(0, 0, 0);
        }

        // 计算第二张图像在拼接图中的起始位置
        Mat pt = new Mat(3, 1, CvType.CV_64FC1);
        pt.put(0,  0, 0, height2 - 1, 1);
        Mat transformedPt = new Mat();
        Core.gemm(homography,  pt, 1, new Mat(), 0, transformedPt);

        double[] data = transformedPt.get(0,  0);
        if (data == null || data.length < 3) {
            System.err.println("警告：变换结果数据不完整，数组长度：" + (data == null ? "null" : data.length));
            return new OverlapInfo(0, 0, 0);
        }

        // 添加除零保护
        if (data[2] == 0) {
            System.err.println("警告：除零错误，data[2]为0");
            return new OverlapInfo(0, 0, 0);
        }
        double y = data[1] / data[2];

        // 计算重叠区域 
        int overlapStart = (int) Math.max(0,  y);
        int overlapHeight = height1 - overlapStart;

        if (overlapHeight <= 0 || overlapHeight > height2) {
            return new OverlapInfo(0, 0, 0);
        }

        return new OverlapInfo(overlapStart, 0, overlapHeight);
    }

    /**
     * 重叠区域信息类 
     */
    public static class OverlapInfo {
        int y;          // 重叠区域在第二张图像中的Y坐标
        int x;          // 重叠区域在第二张图像中的X坐标
        int height;     // 重叠区域高度 

        OverlapInfo(int y, int x, int height) {
            this.y = y;
            this.x = x;
            this.height  = height;
        }

        public int getY() {
            return y;
        }

        public void setY(int y) {
            this.y = y;
        }

        public int getX() {
            return x;
        }

        public void setX(int x) {
            this.x = x;
        }

        public int getHeight() {
            return height;
        }

        public void setHeight(int height) {
            this.height = height;
        }
    }
}