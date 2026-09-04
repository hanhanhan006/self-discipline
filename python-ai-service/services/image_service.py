import cv2
import numpy as np
from PIL import Image
import httpx
from io import BytesIO
from typing import Optional, Dict, Any


class ImageService:
    def __init__(self):
        pass
    
    def validate_image(self, image_url: str, reference_image_url: Optional[str] = None) -> Dict[str, Any]:
        """验证图片真实性"""
        try:
            # 下载图片
            image = self._download_image(image_url)
            if image is None:
                return {"score": 0.0, "reason": "无法下载图片"}
            
            # 转换为OpenCV格式
            image_cv = self._pil_to_cv2(image)
            
            # 计算图片哈希
            image_hash = self._calculate_hash(image_cv)
            
            # 基础检查
            score = 1.0
            reasons = []
            
            # 检查图片尺寸
            height, width = image_cv.shape[:2]
            if width < 100 or height < 100:
                score -= 0.2
                reasons.append("图片尺寸过小")
            
            # 检查图片亮度
            brightness = self._calculate_brightness(image_cv)
            if brightness < 30 or brightness > 220:
                score -= 0.1
                reasons.append("图片亮度异常")
            
            # 如果有参考图片，计算相似度
            if reference_image_url:
                reference_image = self._download_image(reference_image_url)
                if reference_image:
                    reference_cv = self._pil_to_cv2(reference_image)
                    similarity = self._calculate_ssim(image_cv, reference_cv)
                    
                    if similarity > 0.95:
                        score -= 0.5
                        reasons.append("图片与参考图片高度相似")
                    elif similarity > 0.8:
                        score -= 0.2
                        reasons.append("图片与参考图片相似度较高")
            
            # 确保分数在0-1之间
            score = max(0.0, min(1.0, score))
            
            # 判断结果
            if score >= 0.8:
                result = "正常"
            elif score >= 0.6:
                result = "存疑"
            else:
                result = "异常"
            
            return {
                "score": score,
                "reason": "; ".join(reasons) if reasons else "图片验证通过",
                "result": result,
                "hash": image_hash
            }
            
        except Exception as e:
            return {"score": 0.0, "reason": f"验证失败: {str(e)}"}
    
    def _download_image(self, url: str) -> Optional[Image.Image]:
        """下载图片"""
        try:
            response = httpx.get(url, timeout=10, follow_redirects=True)
            response.raise_for_status()
            return Image.open(BytesIO(response.content))
        except Exception:
            return None
    
    def _pil_to_cv2(self, pil_image: Image.Image) -> np.ndarray:
        """PIL图像转OpenCV格式"""
        return cv2.cvtColor(np.array(pil_image), cv2.COLOR_RGB2BGR)
    
    def _calculate_hash(self, image: np.ndarray, hash_size: int = 8) -> str:
        """计算图片感知哈希（pHash）"""
        # 缩小图片
        resized = cv2.resize(image, (hash_size + 1, hash_size))
        
        # 转换为灰度图
        gray = cv2.cvtColor(resized, cv2.COLOR_BGR2GRAY)
        
        # 计算差值
        diff = gray[:, 1:] > gray[:, :-1]
        
        # 生成哈希
        return ''.join(str(b) for b in diff.flatten())
    
    def _calculate_brightness(self, image: np.ndarray) -> float:
        """计算图片平均亮度"""
        gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
        return np.mean(gray)
    
    def _calculate_ssim(self, image1: np.ndarray, image2: np.ndarray) -> float:
        """计算两张图片的SSIM（结构相似性）"""
        # 转换为灰度图
        gray1 = cv2.cvtColor(image1, cv2.COLOR_BGR2GRAY)
        gray2 = cv2.cvtColor(image2, cv2.COLOR_BGR2GRAY)
        
        # 确保尺寸相同
        if gray1.shape != gray2.shape:
            gray2 = cv2.resize(gray2, (gray1.shape[1], gray1.shape[0]))
        
        # 计算均值
        mu1 = cv2.GaussianBlur(gray1, (11, 11), 1.5)
        mu2 = cv2.GaussianBlur(gray2, (11, 11), 1.5)
        
        mu1_sq = mu1 ** 2
        mu2_sq = mu2 ** 2
        mu1_mu2 = mu1 * mu2
        
        # 计算方差和协方差
        sigma1_sq = cv2.GaussianBlur(gray1 ** 2, (11, 11), 1.5) - mu1_sq
        sigma2_sq = cv2.GaussianBlur(gray2 ** 2, (11, 11), 1.5) - mu2_sq
        sigma12 = cv2.GaussianBlur(gray1 * gray2, (11, 11), 1.5) - mu1_mu2
        
        # SSIM常数
        C1 = (0.01 * 255) ** 2
        C2 = (0.03 * 255) ** 2
        
        # 计算SSIM
        ssim_map = ((2 * mu1_mu2 + C1) * (2 * sigma12 + C2)) / \
                   ((mu1_sq + mu2_sq + C1) * (sigma1_sq + sigma2_sq + C2))
        
        return float(np.mean(ssim_map))