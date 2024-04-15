package com.yirong.review.es.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author cyf
 * @Company
 * @date 2019/12/19 17:06
 * @description
 * @modified
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public abstract class EsBaseData implements Serializable {
    private static final long serialVersionUID = -3675199038959873933L;

    /**
     * 索引名称
     */
    private transient String esIndexName;

    /**
     * 类型名称
     */
    private transient String esTypeName;

    /**
     * 类型名称
     */
    private transient String esId;

    /**
     * 高亮
     */
    protected transient Map<String, List<String>> esHighlight;

    /**
     * 设置显示属性，对ES数据格式进行转化等操作
     * @return
     */
    public abstract void setShowProperties();

}
