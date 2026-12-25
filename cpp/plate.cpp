// Classical plate localisation: blur, vertical edges, Otsu, close, contours.
#include <opencv2/opencv.hpp>
#ifdef _WIN32
#define API extern "C" __declspec(dllexport)
#else
#define API extern "C"
#endif

API int find_plate(const unsigned char* bgr, int w, int h, int* out) {
    cv::Mat img(h, w, CV_8UC3, (void*)bgr), g, e, t;
    cv::GaussianBlur(img, g, {5, 5}, 0);
    cv::cvtColor(g, g, cv::COLOR_BGR2GRAY);
    cv::Sobel(g, e, CV_8U, 1, 0, 3);
    cv::threshold(e, t, 0, 255, cv::THRESH_BINARY | cv::THRESH_OTSU);
    cv::morphologyEx(t, t, cv::MORPH_CLOSE,
                     cv::getStructuringElement(cv::MORPH_RECT, {17, 3}));
    std::vector<std::vector<cv::Point>> cs;
    cv::findContours(t, cs, cv::RETR_EXTERNAL, cv::CHAIN_APPROX_SIMPLE);
    double best = 0;
    for (auto& c : cs) {
        cv::Rect r = cv::boundingRect(c);
        double ratio = (double)r.width / r.height;
        double area = (double)r.area() / (w * h);   // relative, not fixed pixels
        if (ratio < 1.2 || ratio > 6.5 || area < 0.005 || area > 0.2) continue;
        double score = cv::mean(e(r))[0] * (1.0 + (double)(r.y + r.height / 2) / h);
        if (score > best) {
            best = score;
            out[0] = r.x; out[1] = r.y; out[2] = r.width; out[3] = r.height;
        }
    }
    return best > 0;
}
