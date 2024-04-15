package wxmp.wxapi;
/**
 *@description: 缓存的接口，由外部继承实现，具体实现那种缓存由外部决定
 *@author:gaorenyao
 *@createTime:2021/6/30 22:54
 *@version:1.0
 */
public interface IWxMemoryCache {

    /**
     * 设置缓存
     * @param key
     * @param value
     */
    public void set(String key,String value);

    /**
     * 带过期时间的缓存，以秒为单位
     * @param keys
     * @param value
     * @param time
     */
    public void setExpire(String keys, String value, long time);

    /**
     * 根据key获取值
     * @param key
     * @return
     */
    public String get(String key);
}
