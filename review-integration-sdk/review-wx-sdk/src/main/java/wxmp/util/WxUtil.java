package wxmp.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import wxmp.entity.*;
import wxmp.wxapi.MsgType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WxUtil {

	/**
	 * 获取微信公众账号的菜单
	 * @param menus	菜单列表
	 * @param matchrule	个性化菜单配置
	 * @return
	 */
	public static JSONObject prepareMenus(List<AccountMenu> menus, Matchrule matchrule) {
		JSONObject root = new JSONObject();
		if(!CollectionUtils.isEmpty(menus)){
			List<AccountMenu> parentAM = new ArrayList<AccountMenu>();
			Map<Long,List<JSONObject>> subAm = new HashMap<Long,List<JSONObject>>();
			for(AccountMenu m : menus){
				if (m.getParentId().intValue() == 0) {//一级菜单
					parentAM.add(m);
				}else{//二级菜单
					if(subAm.get(m.getParentId()) == null){
						subAm.put(m.getParentId(), new ArrayList<JSONObject>());
					}
					List<JSONObject> tmpMenus = subAm.get(m.getParentId());
					tmpMenus.add(getMenuJSONObj(m));
					subAm.put(m.getParentId(), tmpMenus);
				}
			}
			JSONArray arr = new JSONArray();
			for(AccountMenu m : parentAM){
				if(subAm.get(m.getId()) != null){//有子菜单
					arr.add(getParentMenuJSONObj(m,subAm.get(m.getId())));
				}else{//没有子菜单
					arr.add(getMenuJSONObj(m));
				}
			}
			root.put("button", arr);
			root.put("matchrule", JSONObject.toJSON(matchrule).toString());
		}
		//添加消息id
		root.put("msgs", getMsg());
		return root;
	}

	/**
	 * 此方法是构建菜单对象的；构建菜单时，对于  key 的值可以任意定义；
	 * 当用户点击菜单时，会把key传递回来；对已处理就可以了
	 * @param menu
	 * @return
	 */
	public static JSONObject getMenuJSONObj(AccountMenu menu){
		JSONObject obj = new JSONObject();
		obj.put("name", menu.getName());
		obj.put("type", menu.getMtype());
		if(Constants.MENU_NEED_KEY.contains(menu.getMtype())){//事件菜单
			if("fix".equals(menu.getEventType())){//fix 消息
				obj.put("key", "_fix_" + menu.getMsgId());//以 _fix_ 开头
			}else{
				if(StringUtils.isEmpty(menu.getInputCode())){//如果inputcode 为空，默认设置为 subscribe，以免创建菜单失败
					obj.put("key", "subscribe");
				}else{
					obj.put("key", menu.getInputCode());
				}
			}
			//存msgtype id
			obj.put("msgType", menu.getMsgType());
			obj.put("msgId", menu.getMsgId());//
		}else{//链接菜单-view
			obj.put("url", menu.getUrl());
		}
		return obj;
	}

	public static JSONObject getParentMenuJSONObj(AccountMenu menu, List<JSONObject> subMenu){
		JSONObject obj = new JSONObject();
		obj.put("name", menu.getName());
		obj.put("sub_button", subMenu);
		return obj;
	}

    /**
     * 获取消息
     * @return
     */
	public static JSONArray getMsg(){
		JSONArray arr = new JSONArray();
		/*List<MsgText> msgTextList = msgTextDao.getMsgTextList(new MsgText());
		List<MsgNews> msgNews = msgNewsDao.listForPage(new MsgNews());*/
		//TODO
		List<MsgText> msgTextList = new ArrayList<>();
        List<MsgNews> msgNews = new ArrayList<>();
		if(CollectionUtils.isNotEmpty(msgTextList)){
			for (MsgText text:msgTextList) {
				JSONObject obj = new JSONObject();
				obj.put("id",text.getBaseId());
				obj.put("title",text.getTitle());
				obj.put("type", MsgType.Text.toString());
				arr.add(obj);
			}
		}
		if(CollectionUtils.isNotEmpty(msgNews)){
			for (MsgNews news:msgNews) {
				JSONObject obj = new JSONObject();
				obj.put("id",news.getBaseId());
				obj.put("title",news.getTitle());
				obj.put("type", MsgType.News.toString());
				arr.add(obj);
			}
		}
		return arr;
	}

    /**
     * 构造当前菜单数据
     *
     * @param list
     * @return
     */
    public static JSONObject getAccount(List<WxAccount> list, String curentName) {
        JSONObject obj = new JSONObject();
        obj.put("correct", curentName);
        JSONArray arr = new JSONArray();
        if (CollectionUtils.isNotEmpty(list)) {
            for (WxAccount account : list) {
                JSONObject objAccount = new JSONObject();
                objAccount.put("id", account.getId());
                objAccount.put("name", account.getName());
                arr.add(objAccount);
            }
        }
        obj.put("list", arr);
        return obj;
    }

	/**
	 * 判断是否微信返回错误
	 * @param jsonObject
	 * @return
	 */
	public static boolean isWxError(JSONObject jsonObject) {
        if (null == jsonObject || jsonObject.getIntValue("errcode") != 0) {
            return true;
        }
        return false;
    }

    /**
     * 将微信内容的图片、视频等路径进行处理
     * @param element 微信内容（html格式）
     * @return
     */
    public static String parseContent(Element element){

        if(element != null){
            //将微信的路径data-src替换成src
            Elements data_src = element.select("[data-src]");
            if(data_src != null && data_src.size() > 0){
                for(Element el : data_src){
                    el.attr("src",el.attr("data-src"));  //将data-src里的值赋给src
                    el.removeAttr("data-src");
                }
            }
            //对图片增加样式，最大宽度不能超过610
            Elements img_srcs = element.select("img[src]");
            if(img_srcs != null && img_srcs.size() > 0){
                for(Element src :img_srcs){
                    String style = src.attr("style");
                    if(!style.contains("max-width")){
                        src.attr("style","max-width:610px;"+style);
                    }
                    String imgUrl = src.attr("src");
                    if(StringUtil.isNotEmpty(imgUrl) && imgUrl.contains("wx_fmt")){   //去除微信图片的格式化
                        imgUrl = imgUrl.replaceAll("wx_fmt=jpeg&","").replaceAll("wx_fmt=gif&","").replaceAll("wx_fmt=png&","").replaceAll("wx_fmt=jpg&","");
                        imgUrl = imgUrl.replaceAll("wx_fmt=jpeg","").replaceAll("wx_fmt=gif","").replaceAll("wx_fmt=png","").replaceAll("wx_fmt=jpg","");
                        /*if(imgUrl.endsWith("?")){
                            imgUrl = imgUrl.substring(0,imgUrl.length()-1);
                        }*/
                        src.attr("src",imgUrl);
                    }
                }
            }
            //处理内容中含视频的情况
            Elements videos = element.select("iframe.video_iframe"); //查找iframe标签且class为video_iframe
            if(videos != null && videos.size() > 0){  //存在视频
                videos.attr("width","500");
                videos.attr("height","375");
            }
            return element.html();
        }
	    return "";
    }

}
