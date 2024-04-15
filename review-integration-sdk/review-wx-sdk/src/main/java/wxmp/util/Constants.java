package wxmp.util;

import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

/**
 * @author :
 */

public class Constants {

    public static ResourceBundle resourceBundle;
    public static String QINIUURL;   //七牛图片路径
    static {
        resourceBundle = ResourceBundle.getBundle("base_config");
        QINIUURL = resourceBundle.getString("qiniu.url");
    }
    public static final Integer DIGEST_LEN = 64;  //摘要的长度, 避免同步图文报描述超限问题
    public static final String TIMINGKEY = "timing:group";  //定时群发的redis key
	/**
	 * 图片资源状态：0：未引用	1：已被引用
	 */
	public static final Integer IMG_FLAG0 = 0;
	public static final Integer IMG_FLAG1 = 1;
	public static final String SYSTEM_NAME = "SmartWx";
	public static final String SYSTEM_VERSION = "2.1.0";
	public static final String SYSTEM_UPDATE_TIME = "2018-07-06";

    /**
     * 图文信息状态
     */
    public static final Integer STATUS_INIT = 0;   //未同步
    public static final Integer STATUS_SYNCING= 1;   //同步中
    public static final Integer STATUS_SYNC_ERROR= 2; //同步失败
    public static final Integer STATUS_SYNC_SUCCESS = 3;//已同步
    public static final Integer STATUS_WAIT = 4;   //等待群发
    public static final Integer STATUS_SENDING = 5;     //群发中
    public static final Integer STATUS_SEND_ERROR = 6; //群发失败
    public static final Integer STATUS_SEND_SUCCESS = 7;   //成功群发
    public static final Integer STATUS_DELETE = 8; //删除标志（逻辑删除）


    /**
     * 图文审核状态
     */
    public static final Integer AUDIT_STS_WAIT = 0;   //未提审
    public static final Integer AUDIT_STS_ONE= 1;   //一审
    public static final Integer AUDIT_STS_TWO= 2; //二审
    public static final Integer AUDIT_STS_THREE = 3;//三审
    public static final Integer AUDIT_STS_FOUR = 4;   //四审
    public static final Integer AUDIT_STS_FIVE = 5;     //五审
    public static final Integer AUDIT_STS_PASS = 8; //通过
    public static final Integer AUDIT_STS_BACK = 9; //退回

    /**
	 * Token加密密钥
	 */
	public static final String TOKEN_KEY = "_GUyFjkigkjgUKgkjg_h$hjh^JKGGF4542";

	/********************************* 操作信息常量 ***********************************/
	/**
	 * 成功提示
	 **/
	public static final String MSG_SUCCESS = "信息操作成功!";

	/**
	 * 保存成功提示
	 **/
	public static final String MSG_SUCCESS_SAVE = "信息添加成功!";

	/**
	 * 修改成功提示
	 **/
	public static final String MSG_SUCCESS_UPDATE = "信息修改成功!";

	/**
	 * 删除成功提示
	 **/
	public static final String MSG_SUCCESS_DELETE = "信息删除成功!";

	/**
	 * 操作失败提示
	 **/
	public static final String MSG_ERROR = "服务器异常，操作失败!";

	/**
	 * 删除失败提示
	 **/
	public static final String MSG_ERROR_DELETE = "该节点含有子节点";

	/**
	 * 菜单类型-click
	 **/
	public static final String MENU_CLICK = "click";
	/**
	 * 菜单类型-view
	 **/
	public static final String MENU_VIEW = "view";
	/**
	 * 菜单类型-scancode_push
	 **/
	public static final String MENU_SCANCODE_PUSH = "scancode_push";
	/**
	 * 菜单类型-scancode_waitmsg
	 **/
	public static final String MENU_SCANCODE_WAITMSG = "scancode_waitmsg";
	/**
	 * 菜单类型-pic_sysphoto
	 **/
	public static final String MENU_PIC_SYSPHOTO = "pic_sysphoto";
	/**
	 * 菜单类型-pic_photo_or_album
	 **/
	public static final String MENU_PIC_PHOTO_OR_ALBUM = "pic_photo_or_album";
	/**
	 * 菜单类型-pic_weixin
	 **/
	public static final String MENU_PIC_WEIXIN = "pic_weixin";
	/**
	 * 菜单类型-pic_location_selectn
	 **/
	public static final String MENU_LOCATION_SELECT = "location_select";
	/**
	 * 菜单类型-需要设置key的菜单类型
	 **/
	public static final List<String> MENU_NEED_KEY =  Arrays.asList("click", "scancode_push", "scancode_waitmsg", "pic_sysphoto", "pic_photo_or_album", "pic_weixin", "location_select");
	/**
	 * 图文类型-1单图文2多图
	 **/
	public static final Integer MULT_TYPE_SINGLE =  1;

	/**
	 * 图文类型-1单图文2多图
	 **/
	public static final Integer MULT_TYPE_MORE =  2;


}
