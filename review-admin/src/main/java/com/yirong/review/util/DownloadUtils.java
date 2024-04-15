package com.yirong.review.util;

import com.yirong.csp.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 文件下载并监听下载进度
 * @author yweijian
 * @date 2020年7月7日
 * @version 1.0
 * @description
 */
@Slf4j
public abstract class DownloadUtils {
	
	/**
	 * 下载文件
	 * @param path
	 * @return
	 */
	public byte[] download(String path) {
		if(StringUtils.isEmpty(path)) {
			return null;
		}
		InputStream in = null;
		ByteArrayOutputStream out = null;
		try {
			HttpURLConnection connection = (HttpURLConnection) new URL(path.replaceAll(" ", "")).openConnection();
			connection.setRequestMethod("GET");
			int code = connection.getResponseCode();
			if (code == 200 || code == 206) {
				final long total = connection.getContentLength();
				in = connection.getInputStream();
				out = new ByteArrayOutputStream();   
				
				byte[] buffer = new byte[4096];    
				int len = 0;    
				long sum = 0;
				while (-1 != (len = in.read(buffer))) {  
					out.write(buffer, 0, len); 
					sum += len;
					final long finalSum = sum;
                    onProgress(finalSum * 100.0f / total, total);
				}    
				return out.toByteArray();
			}
			return null;
		}catch (Exception e) {
			log.error("下载失败", e);
			return null;
		}finally {
			if(out != null) {
				try {
					out.close();
				} catch (IOException e) {
					log.error("关闭流失败", e);
				}
			}
			if(in != null) {
				try {
					in.close();
				} catch (IOException e) {
					log.error("关闭流失败", e);
				}
			}
		}
	}
	
	
	/**
	 * 流文件
	 * @param in
	 * @return
	 */
	public byte[] download(InputStream in) {
		if(in == null) {
			return null;
		}
		ByteArrayOutputStream out = null;
		try {
			final long total = in.available();
			out = new ByteArrayOutputStream();   
			
			byte[] buffer = new byte[4096];    
			int len = 0;    
			long sum = 0;
			while (-1 != (len = in.read(buffer))) {  
				out.write(buffer, 0, len); 
				sum += len;
				final long finalSum = sum;
                onProgress(finalSum * 100.0f / total, total);
			}    
			return out.toByteArray();
		}catch (Exception e) {
			log.error("下载失败", e);
			return null;
		}finally {
			if(out != null) {
				try {
					out.close();
				} catch (IOException e) {
					log.error("关闭流失败", e);
				}
			}
			if(in != null) {
				try {
					in.close();
				} catch (IOException e) {
					log.error("关闭流失败", e);
				}
			}
		}
	}

	/**
	 * 下载进度条
	 * @param progress
	 * @param total
	 */
	public abstract void onProgress(float progress, long total);
}
