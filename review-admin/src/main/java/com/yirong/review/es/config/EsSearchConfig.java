/*
package com.yirong.review.es.config;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

*/
/**
 * @author cyf
 * @Company 福建亿榕信息科技有限公司
 * @date 2020/3/9 15:10
 * @description ES搜索引擎相关配置
 * @modified
 *//*

@Configuration
public class EsSearchConfig {

    */
/**
     * 索引名称
     *//*

    public static String indexName;

    */
/**
     * 索引类型
     *//*

    public static String[] indexTypes;

    */
/**
     * 集群地址，多个用,隔开
     *//*

    @Value("${elasticsearch.nodes}")
    private List<String> nodes;
    */
/**
     * 使用的协议
     *//*

    @Value("${elasticsearch.schema}")
    private String schema;

    */
/**
     * 用户名称
     *//*

    @Value("${elasticsearch.user-name}")
    private String userName;

    */
/**
     * 密码
     *//*

    @Value("${elasticsearch.password}")
    private String password;

    */
/**
     * 连接超时时间
     *//*

    @Value("${elasticsearch.connect-timeout}")
    private int connectTimeOut;
    */
/**
     * 连接超时时间
     *//*

    @Value("${elasticsearch.socket-timeout}")
    private int socketTimeOut;
    */
/**
     * 获取连接的超时时间
     *//*

    @Value("${elasticsearch.connection-request-timeout}")
    private int connectionRequestTimeOut;
    */
/**
     * 最大连接数
     *//*

    @Value("${elasticsearch.max-connect-total}")
    private int maxConnectNum;
    */
/**
     * 最大路由连接数
     *//*

    @Value("${elasticsearch.max-connect-per-route}")
    private int maxConnectPerRoute;

    @Bean(destroyMethod = "close")
    @Scope("singleton")
    public RestHighLevelClient restHighLevelClient() {
        List<HttpHost> hostList = new ArrayList<>();
        for (String node : nodes) {
            try {
                String[] parts = StringUtils.split(node, ":");
                Assert.notNull(parts, "Must defined");
                Assert.state(parts.length == 2, "Must be defined as 'host:port'");
                hostList.add(new HttpHost(parts[0], Integer.parseInt(parts[1]), schema));
            } catch (RuntimeException ex) {
                throw new IllegalStateException("Invalid ES nodes " + "property '" + node + "'", ex);
            }
        }

        RestClientBuilder builder = RestClient.builder(hostList.toArray(new HttpHost[0]));

        // 异步httpclient连接延时配置
        builder.setRequestConfigCallback(requestConfigBuilder -> {
            requestConfigBuilder.setConnectTimeout(connectTimeOut);
            requestConfigBuilder.setSocketTimeout(socketTimeOut);
            requestConfigBuilder.setConnectionRequestTimeout(connectionRequestTimeOut);
            return requestConfigBuilder;
        });

        // 异步httpclient连接数配置
        builder.setHttpClientConfigCallback(httpClientBuilder -> {
            httpClientBuilder.setMaxConnTotal(maxConnectNum);
            httpClientBuilder.setMaxConnPerRoute(maxConnectPerRoute);
            return httpClientBuilder;
        });

        if (!StringUtils.isEmpty(userName)) {
            final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            //es账号密码（默认用户名为elastic）
            credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(userName, password));
            builder.setHttpClientConfigCallback(new RestClientBuilder.HttpClientConfigCallback() {
                @Override
                public HttpAsyncClientBuilder customizeHttpClient(HttpAsyncClientBuilder httpClientBuilder) {
                    httpClientBuilder.disableAuthCaching();
                    return httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                }
            });
        }

        return new RestHighLevelClient(builder);
    }

    @Value("${elasticsearch.index.name}")
    public void setIndexName(String indexName){
        EsSearchConfig.indexName = indexName;
    }

    @Value("${elasticsearch.index.types}")
    public void setIndexType(String[] indexTypes){
        EsSearchConfig.indexTypes = indexTypes;
    }
}

*/
