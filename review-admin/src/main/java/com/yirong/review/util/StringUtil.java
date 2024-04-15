package com.yirong.review.util;

import com.yirong.csp.common.utils.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class StringUtil {

	/**
	 * 功能描述：判断字符串为空（包含null及""）
	 * 
	 * @author 刘捷(liujie)
	 *         <p>
	 *         创建日期 ：2017-5-4 下午2:22:23
	 *         </p>
	 *         <p>
	 *         修改历史 ：(修改人，修改时间，修改原因/内容)
	 *         </p>
	 * 
	 * @param str
	 *            需要判断的字符串
	 * @return true为空 false不为空
	 * 
	 */
	public static boolean isNullOrEmpty(String str) {
		boolean flag = false;
		if (null == str || str.length() == 0) {
			flag = true;
		}
		return flag;
	}

	/**
	 * 功能描述：判断字符串不为空（包含null及""）
	 * 
	 * @author 刘捷(liujie)
	 *         <p>
	 *         创建日期 ：2017-5-4 下午2:22:23
	 *         </p>
	 *         <p>
	 *         修改历史 ：(修改人，修改时间，修改原因/内容)
	 *         </p>
	 * 
	 * @param str
	 *            需要判断的字符串
	 * @return true不为空 false为空
	 * 
	 */
	public static boolean isNotNullOrEmpty(String str) {
		return !isNullOrEmpty(str);
	}


	/**
	 * 根据分隔符将字符串转成List
	 * @param str
	 * @param split
	 * @return
	 */
	public static List<String> StringToList(String str, String split) {
		if (str == null || str.equals("")) return null;

		List<String> result = new ArrayList<String>();
		String[] strs = str.split(split);
		for (String s : strs) {
			result.add(s);
		}
		return result;
	}

	public static String replaceStr(String s) {
		if (StringUtils.isEmpty(s)) {
			return "";
		}
		String star = "";
		if (s.length() > 8) {
			for (int i = 0; i < s.length() - 8; i++) {
				star += "*";
			}
			s = s.replaceAll("([0-9a-zA-Z|!|@|#|$|%|&|_|-|\\.|*]{4}).*([0-9a-zA-Z|!|@|#|$|%|&|_|-|\\.]{4})", "$1" + star + "$2");
		} else {
			s = new StringBuffer(s).replace(3, 6, "****").toString();
		}
		return s;
	}
}
