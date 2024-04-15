package wxmp.wxapi;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import wxmp.entity.*;
import wxmp.exception.WxError;
import wxmp.exception.WxErrorException;
import wxmp.util.*;
import wxmp.vo.TemplateMessage;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 微信 客户端，统一处理微信相关接口
 */
public class WxApiClient {
    private Logger log = Logger.getLogger(WxApiClient.class);

    private IWxMemoryCache wxMemoryCache;

    public WxApiClient(IWxMemoryCache wxMemoryCache) {
        this.wxMemoryCache = wxMemoryCache;
    }

    // 获取accessToken
    public String getAccessToken(WxAccount account) throws WxErrorException {
        AccessToken accessTokenEntity = getAccessTokenEntity(account);
        return accessTokenEntity == null ? null : accessTokenEntity.getAccessToken();
    }

    // 获取accessToken实体
    public AccessToken getAccessTokenEntity(WxAccount account) throws WxErrorException {
        // 获取唯一的accessToken，如果是多账号，请自行处理
        AccessToken token = WxMemoryCacheClient.getAccessToken(account.getAppid(), wxMemoryCache);
        if (token != null && !token.isExpires() && WxApi.getCallbackIp(token.getAccessToken())) {// 不为空，并且没有过期
            log.info("服务器缓存 accessToken == " + token.toString());
            return token;
        } else {
            token = WxApi.getAccessToken(account.getAppid(), account.getAppsecret());
            if (token != null) {
                if (token.getErrcode() == null) {
                    WxMemoryCacheClient.addAccessToken(account.getAppid(), token, wxMemoryCache);
                    return token;
                } else {
                    throw new WxErrorException(WxError.newBuilder().setErrorCode(token.getErrcode()).setErrorMsg(token.getErrmsg()).build());
                }
            }
            return null;
        }
    }

    // 获取jsTicket
    public String getJSTicket(WxAccount account)
            throws WxErrorException {
        //获取新的token和生成ticket的token相比较，如果不一样，则被刷新的token，要重新生成ticke
        AccessToken ticketAccessToken = WxMemoryCacheClient.getTicketAccessToken(account.getAppid(), wxMemoryCache);
        AccessToken accessToken = WxMemoryCacheClient.getAccessToken(account.getAppid(), wxMemoryCache);
        if (ticketAccessToken != null && accessToken != null)
            log.info("缓存中的ticketToken:" + ticketAccessToken.toString() + "，和缓存中的token:" + accessToken.toString());
        JSTicket jsTicket = WxMemoryCacheClient.getJSTicket(account.getAppid(), wxMemoryCache);
        if (accessToken != null && !accessToken.isExpires() && jsTicket != null && !jsTicket.isExpires() && ticketAccessToken != null && ticketAccessToken.getAccessToken().trim().equals(accessToken.getAccessToken().trim())) {// 不为空，并且没有过期
            log.info("获取缓存中的ticket");
            return jsTicket.getTicket();
        } else {
            AccessToken token = getAccessTokenEntity(account);
            log.info("获取新的token" + token);
            //缓存获取票据的token
            WxMemoryCacheClient.addTicketAccessToken(account.getAppid(), token, wxMemoryCache);
            jsTicket = WxApi.getJSTicket(token.getAccessToken());
            log.info("获取新的ticket");
            if (jsTicket != null) {
                if (jsTicket.getErrcode() == null) {
                    WxMemoryCacheClient.addJSTicket(account.getAppid(), jsTicket, wxMemoryCache);
                    return jsTicket.getTicket();
                } else {
                    throw new WxErrorException(WxError.newBuilder().setErrorCode(jsTicket.getErrcode()).setErrorMsg(jsTicket.getErrmsg()).build());
                }
            }
            return null;
        }
    }

    // 获取OAuthAccessToken
    public OAuthAccessToken getOAuthAccessToken(WxAccount account, String code)
            throws WxErrorException {
        // 获取唯一的accessToken，如果是多账号，请自行处理
        OAuthAccessToken token = WxMemoryCacheClient.getOAuthAccessToken(account.getAppid(), wxMemoryCache);
        if (token != null && !token.isExpires()) {// 不为空，并且没有过期
            return token;
        } else {
            token = WxApi.getOAuthAccessToken(account.getAppid(), account.getAppsecret(), code);
            if (token != null) {
                if (token.getErrcode() != null) {// 获取失败
                    throw new WxErrorException(WxError.newBuilder().setErrorCode(-1).setErrorMsg(token.getErrmsg()).build());
                } else {
                    token.setOpenid(null);// 获取OAuthAccessToken的时候设置openid为null；不同用户openid缓存
                    WxMemoryCacheClient.addOAuthAccessToken(account.getAppid(), token, wxMemoryCache);
                    return token;
                }
            }
            return null;
        }
    }

    // 获取openId
    public String getOAuthOpenId(WxAccount account, String code)
            throws WxErrorException {
        OAuthAccessToken token = WxApi.getOAuthAccessToken(account.getAppid(), account.getAppsecret(), code);
        if (token != null) {
            if (token.getErrcode() != null) {// 获取失败
                throw new WxErrorException(WxError.newBuilder().setErrorCode(-1).setErrorMsg(token.getErrmsg()).build());
            } else {
                return token.getOpenid();
            }
        }
        return null;
    }

    //创建用户标签
    public JSONObject createUserTag(String userTags, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getCreateUserTag(accessToken);
        return WxApi.httpsRequest(url, HttpMethod.POST, userTags);
    }

    //获取标签下粉丝列表
    public JSONObject getUserListByTag(String tagId, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getUserListByTag(accessToken);
        return WxApi.httpsRequest(url, HttpMethod.POST, tagId);
    }

    //删除用户标签
    public JSONObject deleteUserTag(String tagId, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getDeleteUserTag(accessToken);
        return WxApi.httpsRequest(url, HttpMethod.POST, tagId);
    }

    // 发布菜单
    public JSONObject publishMenus(String menus, WxAccount account)
            throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getMenuCreateUrl(accessToken);
        JSONObject rstObj = WxApi.httpsRequest(url, HttpMethod.POST, menus);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    // 创建个性化菜单
    public JSONObject publishAddconditionalMenus(String menus, WxAccount account)
            throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getMenuAddconditionalUrl(accessToken);
        JSONObject rstObj = WxApi.httpsRequest(url, HttpMethod.POST, menus);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    // 删除菜单
    public JSONObject deleteMenu(WxAccount account)
            throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getMenuDeleteUrl(accessToken);
        JSONObject rstObj = WxApi.httpsRequest(url, HttpMethod.POST, null);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 获取微信粉丝（openid）
     *
     * @param nextOpenId 每次获取的最后一个用户的OPENID
     * @param account    微信号
     * @return
     * @throws WxErrorException
     */
    public JSONObject syncAccountFans(String nextOpenId, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getFansListUrl(accessToken, nextOpenId);
        JSONObject rstObj = WxApi.httpsRequest(url, HttpMethod.POST);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 获取微信粉丝信息
     *
     * @param openId
     * @param account
     * @return
     * @throws WxErrorException
     */
    public JSONObject accountFansInfo(String openId, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getFansInfoUrl(accessToken, openId);
        JSONObject rstObj = WxApi.httpsRequest(url, HttpMethod.GET);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 获取素材
     *
     * @param mediaType 素材类型
     * @param offset    开始位置
     * @param count     获取数量
     * @return
     */
    public Material syncBatchMaterial(MediaType mediaType, Integer offset, Integer count, WxAccount account)
            throws WxErrorException {
        String accessToken = getAccessToken(account);
        String url = WxApi.getBatchMaterialUrl(accessToken);
        JSONObject bodyObj = new JSONObject();
        bodyObj.put("type", mediaType.toString());
        bodyObj.put("offset", offset);
        bodyObj.put("count", count);
        String body = bodyObj.toString();
        try {
            JSONObject jsonObj = WxApi.httpsRequest(url, "POST", body);
            if (jsonObj.containsKey("errcode")) {// 获取素材失败
                throw new WxErrorException(WxError.fromJson(jsonObj));
            } else {
                Material material = new Material();
                material.setTotalCount(jsonObj.getIntValue("total_count"));  //获取总条数
                material.setItemCount(jsonObj.getIntValue("item_count"));  //当前获取图文个数
                JSONArray arr = jsonObj.getJSONArray("item");
                if (arr != null && arr.size() > 0) {
                    List<MaterialItem> itemList = new ArrayList<MaterialItem>();
                    for (int i = 0; i < arr.size(); i++) {
                        JSONObject item = arr.getJSONObject(i);
                        MaterialItem materialItem = new MaterialItem();
                        materialItem.setMediaId(item.getString("media_id"));
                        materialItem.setUpdateTime(item.getLong("update_time") * 1000L);
                        if (item.containsKey("content")) {// mediaType=news （图文消息）
                            JSONArray articles = item.getJSONObject("content").getJSONArray("news_item");
                            List<MsgArticle> newsItems = new ArrayList<>();
                            for (int j = 0; j < articles.size(); j++) {   //图文信息
                                JSONObject article = articles.getJSONObject(j);
                                MsgArticle ma = new MsgArticle();
                                ma.setTitle(article.getString("title"));
                                ma.setThumbMediaId(article.getString("thumb_media_id"));

                                ma.setShowCoverPic(article.getIntValue("show_cover_pic"));
                                ma.setDigest(article.getString("digest"));
                                ma.setAuthor(article.getString("author"));
                                ma.setContentSourceUrl(article.getString("content_source_url"));

                                //需要对内容中的图片、视频链接进行处理
                                String content = article.getString("content");
                                Document document = Jsoup.parse(content);
                                if (document != null) {
                                    //将微信内容的图片、视频等路径进行处理
                                    content = WxUtil.parseContent(document);
                                }
                                ma.setContent(content);
                                ma.setUrl(article.getString("url"));
                                ma.setMediaId(item.getString("media_id"));
                                ma.setNewsIndex(j);
                                ma.setAuditStatus(Constants.AUDIT_STS_WAIT);
                                newsItems.add(ma);
                            }
                            materialItem.setNewsItems(newsItems);
                        } else {//其他类型（图片、语音、视频）的返回名称跟路径
                            materialItem.setName(item.getString("name"));
                            materialItem.setUrl(item.getString("url"));
                        }
                        itemList.add(materialItem);
                    }
                    material.setItems(itemList);
                }
                return material;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 根据openid群发接口
     *
     * @param mediaId：素材的id；通过素材管理,或者上传素材获取
     * @param msgType
     * @param account
     * @return
     */
    public JSONObject massSendByOpenIds(List<String> openids, String mediaId, MsgType msgType, WxAccount account)
            throws WxErrorException {
        if (openids != null && openids.size() > 0) {
            JSONObject postObj = new JSONObject();
            JSONObject media = new JSONObject();
            postObj.put("touser", openids);
            media.put("media_id", mediaId);
            postObj.put(msgType.toString(), media);
            postObj.put("msgtype", msgType.toString());
            String accessToken = getAccessToken(account);
            JSONObject rstObj = WxApi.httpsRequest(WxApi.getMassSendUrl(accessToken), HttpMethod.POST, postObj.toString());
            if (WxUtil.isWxError(rstObj)) {
                throw new WxErrorException(WxError.fromJson(rstObj));
            }
            return rstObj;
        }
        return null;
    }

    /**
     * 根据openid群发文本消息
     *
     * @param openids
     * @param content
     * @param account
     * @return
     */
    public JSONObject massSendTextByOpenIds(List<String> openids, String content, WxAccount account)
            throws WxErrorException {
        if (openids != null && openids.size() > 0) {
            if (openids.size() == 1) {// 根据openId群发，size至少为2
                openids.add("1");
            }
            String[] arr = (String[]) openids.toArray(new String[openids.size()]);
            JSONObject postObj = new JSONObject();
            JSONObject text = new JSONObject();
            postObj.put("touser", arr);
            text.put("content", content);
            postObj.put("text", text);
            postObj.put("msgtype", MsgType.Text.toString());
            String accessToken = getAccessToken(account);
            JSONObject rstObj = WxApi.httpsRequest(WxApi.getMassSendUrl(accessToken), HttpMethod.POST, postObj.toString());
            if (WxUtil.isWxError(rstObj)) {
                throw new WxErrorException(WxError.fromJson(rstObj));
            }
            return rstObj;
        }
        return null;
    }

    /**
     * 发送客服消息
     *
     * @param openid
     * @param content 消息内容
     * @return
     */
    public JSONObject sendCustomTextMessage(String openid, String content, WxAccount account)
            throws WxErrorException {
        if (!StringUtils.isBlank(openid) && !StringUtils.isBlank(content)) {
            String accessToken = getAccessToken(account);
            content = WxMessageBuilder.prepareCustomText(openid, content);
            JSONObject rstObj = WxApi.httpsRequest(WxApi.getSendCustomMessageUrl(accessToken), HttpMethod.POST, content);
            if (WxUtil.isWxError(rstObj)) {
                throw new WxErrorException(WxError.fromJson(rstObj));
            }
            return rstObj;
        }
        return null;
    }

    /**
     * 发送客服消息
     *
     * @param openid
     * @param account 消息内容
     * @return
     */
    public JSONObject sendCustomNews(String openid, MsgNews msgNews, WxAccount account)
            throws WxErrorException {
        String content = "";
        if (!StringUtils.isBlank(openid)) {
            String accessToken = getAccessToken(account);
            content = WxMessageBuilder.prepareCustomNews(openid, msgNews);
            JSONObject rstObj = WxApi.httpsRequest(WxApi.getSendCustomMessageUrl(accessToken), HttpMethod.POST, content);
            if (WxUtil.isWxError(rstObj)) {
                throw new WxErrorException(WxError.fromJson(rstObj));
            }
            return rstObj;
        }
        return null;
    }

    /**
     * 发送模板消息
     *
     * @param tplMsg
     * @param account 消息内容
     * @return
     */
    public JSONObject sendTemplateMessage(TemplateMessage tplMsg, WxAccount account)
            throws WxErrorException {
        if (tplMsg != null) {
            String accessToken = getAccessToken(account);
            JSONObject jsonObject = WxApi.httpsRequest(WxApi.getSendTemplateMessageUrl(accessToken), HttpMethod.POST, tplMsg.toString());
            if (WxUtil.isWxError(jsonObject)) {
                throw new WxErrorException(WxError.fromJson(jsonObject));
            }
            return jsonObject;
        }
        return null;
    }

    /**
     * 创建临时二维码
     *
     * @param expireSecodes 该二维码有效时间，以秒为单位。 最大不超过2592000（即30天），此字段如果不填，则默认有效期为30秒。
     * @param scene         临时二维码时为32位非0整型，永久二维码时最大值为100000（目前参数只支持1--100000)
     * @return
     */
    public byte[] createQRCode(Integer expireSecodes, Integer scene, WxAccount account)
            throws WxErrorException {
        if (scene != null) {
            String accessToken = getAccessToken(account);
            String postBody = WxApi.getQrcodeJson(expireSecodes, scene);
            JSONObject jsObj = WxApi.httpsRequest(WxApi.getCreateQrcodeUrl(accessToken), HttpMethod.POST, postBody);
            if (jsObj != null) {
                String ticket = jsObj.getString("ticket");
                if (!StringUtils.isBlank(ticket)) {
                    return WxApi.httpsRequestByte(WxApi.getShowQrcodeUrl(ticket), HttpMethod.GET);
                }
                return null;
            }
        }
        return null;
    }

    // 创建永久字符串二维码
    public byte[] createQRCodeLimit(String qrcodeStr, WxAccount account)
            throws WxErrorException {
        if (!StringUtils.isBlank(qrcodeStr)) {
            String accessToken = getAccessToken(account);
            String postBody = WxApi.getQrcodeLimitJson(qrcodeStr);
            JSONObject jsObj = WxApi.httpsRequest(WxApi.getCreateQrcodeUrl(accessToken), HttpMethod.POST, postBody);
            if (jsObj != null) {
                String ticket = jsObj.getString("ticket");
                if (!StringUtils.isBlank(ticket)) {
                    return WxApi.httpsRequestByte(WxApi.getShowQrcodeUrl(ticket), HttpMethod.GET);
                }
                return null;
            }
        }
        return null;
    }

    // 上传永久图片
    public JSONObject uploadMaterialImg(String filePath, WxAccount account, IWxMemoryCache wxMemoryCache)
            throws Exception {
        String accessToken = getAccessToken(account);
        // 上传永久图片素材
        JSONObject rstObj = WxApi.addMaterial(WxApi.getMaterialImgUrl(accessToken), filePath);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 上传图文消息内的图片获取URL
     *
     * @param imgSrc  网络图片地址
     * @param account 微信账号
     * @return
     * @throws Exception
     */
    public String uploadImgByUrl(String imgSrc, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        // 上传永久图片素材
        JSONObject rstObj = WxApi.uploadMediaByUrl(WxApi.UPLOAD_MATERIAL_IMG, imgSrc, accessToken, null);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj.getString("url");
    }

    /**
     * 新增其他类型永久素材(本地文件)
     *
     * @param filePath     文件路径
     * @param materialType 媒体类型
     * @param account      微信账号
     * @return
     * @throws Exception
     */
    public JSONObject addMaterial(String filePath, String materialType, WxAccount account)
            throws Exception {
        String accessToken = getAccessToken(account);
        // 上传永久图片素材
        JSONObject rstObj = WxApi.addMaterial(WxApi.getMaterialUrl(accessToken, materialType), filePath);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 新增其他类型永久素材(非本地文件)
     *
     * @param url          素材路径(网络地址)
     * @param materialType 媒体类型
     * @param account      微信账号
     * @return
     * @throws Exception
     */
    public JSONObject addMaterialByUrl(String url, String materialType, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        // 上传永久图片素材
        JSONObject rstObj = WxApi.uploadMediaByUrl(WxApi.ADD_MATERIAL, url, accessToken, materialType);
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 根据media_id获取永久图文素材
     *
     * @param media_id
     * @param account
     * @return
     */
    public JSONObject getMaterial(String media_id, WxAccount account)
            throws WxErrorException {
        JSONObject postObj = new JSONObject();
        postObj.put("media_id", media_id);
        String accessToken = getAccessToken(account);
        return WxApi.httpsRequest(WxApi.getMaterial(accessToken), HttpMethod.POST, postObj.toString());
    }

    /**
     * 根据media_id获取封面图素材
     *
     * @param media_id
     * @param account
     * @return
     */
    public byte[] getThumbMaterial(String media_id, WxAccount account) throws WxErrorException {
        JSONObject postObj = new JSONObject();
        postObj.put("media_id", media_id);
        String accessToken = getAccessToken(account);
        return WxApi.httpsRequestByte(WxApi.getMaterial(accessToken), HttpMethod.POST, postObj.toString());
    }

    /**
     * 根据media_id删除永久图文素材
     *
     * @param media_id
     * @param account
     * @return
     */
    public JSONObject deleteMaterial(String media_id, WxAccount account)
            throws WxErrorException {
        JSONObject postObj = new JSONObject();
        postObj.put("media_id", media_id);
        String accessToken = getAccessToken(account);
        JSONObject rstObj = WxApi.httpsRequest(WxApi.getDelMaterialURL(accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 更新永久图文素材
     *
     * @param articles 图文信息
     * @param mediaId  微信图文mediaId
     * @param account  微信账号
     * @return
     * @throws Exception
     */
    public void updateMaterial(List<MsgArticle> articles, String mediaId, WxAccount account)
            throws WxErrorException {
        String accessToken = getAccessToken(account);
        for (MsgArticle news : articles) {
            JSONObject jsonObj = new JSONObject();
            // 上传图片素材
            jsonObj.put("thumb_media_id", news.getThumbMediaId());
            if (news.getAuthor() != null) {
                jsonObj.put("author", news.getAuthor());
            } else {
                jsonObj.put("author", "");
            }
            if (news.getTitle() != null) {
                jsonObj.put("title", news.getTitle());
            } else {
                jsonObj.put("title", "");
            }
            if (news.getContentSourceUrl() != null) {
                jsonObj.put("content_source_url", news.getContentSourceUrl());
            } else {
                jsonObj.put("content_source_url", "");
            }
            if (news.getDigest() != null) {
                jsonObj.put("digest", news.getDigest());
            } else {
                jsonObj.put("digest", "");
            }
            if (news.getShowCoverPic() != null) {
                jsonObj.put("show_cover_pic", news.getShowCoverPic());
            } else {
                jsonObj.put("show_cover_pic", 0);
            }
            /*jsonObj.put("need_open_comment", news.getOpencomment());
            jsonObj.put("only_fans_can_comment", news.getFanscancomment());*/
            jsonObj.put("content", news.getContent());
            JSONObject postObj = new JSONObject();
            postObj.put("media_id", mediaId);
            postObj.put("index", news.getNewsIndex());
            postObj.put("articles", jsonObj);
            JSONObject rstObj = WxApi.httpsRequest(WxApi.getUpdateNewsMaterialUrl(accessToken), HttpMethod.POST, postObj.toString());
            if (WxUtil.isWxError(rstObj)) {
                throw new WxErrorException(WxError.fromJson(rstObj));
            }
        }
    }

    public JSONObject updateNewsMaterial2(JSONObject jsonObj, int index, String mediaId, WxAccount account)
            throws Exception {
        String accessToken = getAccessToken(account);
        JSONObject postObj = new JSONObject();
        postObj.put("media_id", mediaId);
        postObj.put("index", index);
        postObj.put("articles", jsonObj);
        JSONObject rstObj = WxApi.httpsRequest(WxApi.getUpdateNewsMaterialUrl(accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    // 新增多图文永久素材
    public JSONObject addMoreNewsMaterial2(JSONArray arryarticles, WxAccount account)
            throws Exception {
        String accessToken = getAccessToken(account);
        JSONObject postObj = new JSONObject();
        postObj.put("articles", arryarticles);
        JSONObject rstObj = WxApi.httpsRequest(WxApi.getNewsMaterialUrl(accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    // 新建草稿
    public JSONObject addDraft(JSONArray arryarticles, WxAccount account)
            throws Exception {
        String accessToken = getAccessToken(account);
        JSONObject postObj = new JSONObject();
        postObj.put("articles", arryarticles);
        JSONObject rstObj = WxApi.httpsRequest(WxApi.getAddGraft(accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    // 发布
    public JSONObject publishSubmit(String mediaId, WxAccount account)
            throws Exception {
        String accessToken = getAccessToken(account);
        JSONObject postObj = new JSONObject();
        postObj.put("media_id", mediaId);
        JSONObject rstObj = WxApi.httpsRequest(WxApi.getPublishSubmit(accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 同步图文信息至微信后台
     *
     * @param articles
     * @param account
     * @return
     * @throws WxErrorException
     */
    public JSONObject addNews(List<MsgArticle> articles, WxAccount account) throws WxErrorException {
        String accessToken = getAccessToken(account);
        JSONArray jsonArr = new JSONArray();
        for (MsgArticle news : articles) {
            JSONObject jsonObj = new JSONObject();
            // 上传图片素材
            jsonObj.put("thumb_media_id", news.getThumbMediaId());
            if (news.getAuthor() != null) {
                jsonObj.put("author", news.getAuthor());
            } else {
                jsonObj.put("author", "");
            }
            if (news.getTitle() != null) {
                jsonObj.put("title", news.getTitle());
            } else {
                jsonObj.put("title", "");
            }
            if (news.getContentSourceUrl() != null) {
                jsonObj.put("content_source_url", news.getContentSourceUrl());
            } else {
                jsonObj.put("content_source_url", "");
            }
            if (news.getDigest() != null) {
                jsonObj.put("digest", news.getDigest());
            } else {
                jsonObj.put("digest", "");
            }
            if (news.getShowCoverPic() != null) {
                jsonObj.put("show_cover_pic", news.getShowCoverPic());
            } else {
                jsonObj.put("show_cover_pic", 0);   //默认内容里不显示封面图
            }
            jsonObj.put("content", news.getContent());
            if (account.getCommentFlag() == 1) {   //公众号有留言功能
                jsonObj.put("need_open_comment", account.getCommentFlag());
                jsonObj.put("only_fans_can_comment", account.getCommentFlag());
            }
            jsonArr.add(jsonObj);
        }
        JSONObject postObj = new JSONObject();
        postObj.put("articles", jsonArr);
        JSONObject rstObj = WxApi.httpsRequest(WxApi.getNewsMaterialUrl(accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 群发图文信息
     *
     * @param mediaId
     * @param msgType
     * @param account
     * @param isAll   是否群发至所有人
     * @param tagId   按tagId群发
     * @return
     * @throws WxErrorException
     */
    public JSONObject sendAllNews(String mediaId, MsgType msgType, WxAccount account, boolean isAll, String tagId)
            throws WxErrorException {
        JSONObject postObj = new JSONObject();
        JSONObject filter = new JSONObject();
        JSONObject media = new JSONObject();
        filter.put("is_to_all", isAll);
        filter.put("tag_id", tagId == null ? "" : tagId);
        postObj.put("filter", filter);
        media.put("media_id", mediaId);
        postObj.put(msgType.toString(), media);
        postObj.put("msgtype", msgType.toString());
        postObj.put("send_ignore_reprint", "1"); //当 send_ignore_reprint 参数设置为1时，文章被判定为转载时，且原创文允许转载时，将继续进行群发操作。
        String accessToken = getAccessToken(account);
        JSONObject rstObj = WxApi.httpsRequest(String.format(WxApi.MASS_TAG, accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }


    /**
     * 获取群发状态
     *
     * @param msgId   群发时返回的msg_id
     * @param account 微信账号
     * @return
     * @throws WxErrorException
     */
    public JSONObject getGroupSendStatus(String msgId, WxAccount account) throws WxErrorException {
        JSONObject postObj = new JSONObject();
        postObj.put("msg_id", msgId);
        String accessToken = getAccessToken(account);
        JSONObject rstObj = WxApi.httpsRequest(String.format(WxApi.MASS_STATUS, accessToken), HttpMethod.POST, postObj.toString());
        if (WxUtil.isWxError(rstObj)) {
            throw new WxErrorException(WxError.fromJson(rstObj));
        }
        return rstObj;
    }

    /**
     * 群发预览
     *
     * @param openid  接收消息用户对应该公众号的openid
     * @param mediaId 消息的mediaId
     * @param msgType 消息类型
     * @param account 微信公众号
     * @return
     * @throws WxErrorException
     */
    public JSONObject massPreviewByOpenId(String openid, String mediaId, MsgType msgType, WxAccount account)
            throws WxErrorException {
        if (StringUtils.isNotEmpty(openid)) {
            JSONObject postObj = new JSONObject();
            JSONObject media = new JSONObject();
            postObj.put("touser", openid);
            media.put("media_id", mediaId);
            postObj.put(msgType.toString(), media);
            postObj.put("msgtype", msgType.toString());
            String accessToken = getAccessToken(account);
            JSONObject rstObj = WxApi.httpsRequest(WxApi.getMassPreviewUrl(accessToken), HttpMethod.POST, postObj.toString());
            if (WxUtil.isWxError(rstObj)) {
                throw new WxErrorException(WxError.fromJson(rstObj));
            }
            return rstObj;
        }
        return null;
    }

    /**
     * 将文章的封面图、内容图片上传至微信后台
     *
     * @param account
     * @param article
     * @return
     */
    public MsgArticle uploadImgToWx(WxAccount account, MsgArticle article) throws WxErrorException {
        //1 上传封面图至微信
        String remoteUrl = article.getPicUrl();   //远程路径
        String thumbMediaId = "";
        //String picUrl = "";
        JSONObject json = addMaterialByUrl(remoteUrl, MediaType.Thumb.toString(), account);
        if (json != null) {
            thumbMediaId = json.getString("media_id");
            //picUrl = json.getString("url");
        }
        log.info("上传封面图成功:" + json);

        //获取图文中的img路径
        List<String> imgSrcs = new ArrayList<>();
        String content = article.getContent();
        if (content.contains("img")) {
            imgSrcs = HtmlRegexpUtil.getImgUrls(content);  //获取内容中的所有图片路径
        }

        //获取图文中的背景图
        if (content.contains("url")) {
            Pattern p = Pattern.compile("<*style[^>]*url\\s*\\(([^)]*)[\\)]");
            Matcher m = p.matcher(content);
            while (m.find()) {
                String url = m.group(1);
                url = url.replace("&quot;", "")
                        .replace("(\"", "")
                        .replace("(\'", "");
                imgSrcs.add(url);
            }
        }

        //2 上传图文消息内的图片至微信后台
        for (String imgsrc : imgSrcs) {
            //如果图片路径为空或者是cur格式的或者已是微信图片，则忽略上传
            if (StringUtils.isEmpty(imgsrc) || imgsrc.startsWith("http://mmbiz.qpic.cn/mmbiz_jpg/") || imgsrc.toLowerCase().endsWith(".cur")) {
                log.info("忽略上传：" + imgsrc);
                continue;
            }
            log.info("上传图片=" + imgsrc);
            try {
                String url = uploadImgByUrl(imgsrc, account);
                content = content.replace(imgsrc, url);
            } catch (WxErrorException e) {
                //content = content.replace(imgsrc, "");
                log.error("上传失败：" + e.getMessage());
                //删除封面图
                if (StringUtils.isNotEmpty(thumbMediaId)) {
                    deleteMaterial(thumbMediaId, account);
                }
                throw e;
            }
        }
        //更新article
        article.setThumbMediaId(thumbMediaId);
        article.setContent(content);
        return article;
    }
    public static Map<String, String[]> data_cube = new HashMap<>();
    /**
     * 获取图文群发每日数据-1d-POST
     */
    public static final String GET_ARTICLE_SUMMARY = "https://api.weixin.qq.com/datacube/getarticlesummary?access_token=%s";
    static {
        data_cube.put("getarticlesummary", new String[]{"1", GET_ARTICLE_SUMMARY});
    }
    /**
     * 获取图文群发每日数据
     * {@link /https://mp.weixin.qq.com/wiki?t=resource/res_main&id=mp1421141084}
     *
     * @param accessToken
     * @param start
     * @param end
     * @return
     * @throws WxErrorException
     */
    public static JSONObject getArticleSummary(String accessToken, String start, String end) throws WxErrorException {
        return forDataCube(accessToken, "getarticlesummary", start, end);
    }

    /**
     * 获取数据的起始日期，start和end的差值需小于“最大时间跨度”
     * （比如最大时间跨度为1时，start和end的差值只能为0，才能小于1），否则会报错
     *
     * @param accessToken
     * @param dcu         统计方法选择 (例如：getusersummary)
     * @param start       开始时间
     * @param end         结束时间
     * @return
     * @throws WxErrorException
     */
    public static JSONObject forDataCube(String accessToken, String dcu, String start, String end) throws WxErrorException {

        String[] cube = data_cube.get(dcu);
        if (cube == null) {
            throw new WxErrorException(WxError.newBuilder().setErrorCode(-7).setErrorMsg("无法获取统计方法").build());
        }
        String url = String.format(cube[1], accessToken);
        int days = 0;
        try {
            days = DateUtil.dayDiff(start, end);
        } catch (ParseException e) {
            throw new WxErrorException(WxError.newBuilder().setErrorCode(-4).setErrorMsg("时间转化出错").build());
        }
        //最大时间跨度
        if (days < 0 || days >= Integer.parseInt(cube[0])) {
            throw new WxErrorException(WxError.newBuilder().setErrorCode(9001031).setErrorMsg("时间区间不合法").build());
        }
        JSONObject json = new JSONObject();
        json.put("begin_date", start);
        json.put("end_date", end);
        String result = HttpClientUtils.sendHttpPost(url, json.toJSONString());
        WxError wxError = WxError.fromJson(result);
        if (wxError.getErrorCode() != 0) {
            throw new WxErrorException(wxError);
        }

        return JSONObject.parseObject(result);
    }
}
