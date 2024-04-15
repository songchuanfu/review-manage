package com.yirong.review.es.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.util.Assert;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 高亮信息对象
 *
 * @author cyf
 */
@Getter
@Setter
public class EsHighLight {
    /**
     * 高亮前缀
     */
    private String preTag;

    /**
     * 高亮后缀
     */
    private String postTag;

    /**
     * 高亮字段列表
     */
    private List<String> fields;

    private Integer fragmentSize =6000;

    /**
     * 构造高亮对象
     * @param field 字段（不能为空）
     */
    public EsHighLight(@NotNull String... field) {
        Assert.notNull(field,"字段不能为空");
        this.fields = new ArrayList<>(2);
        this.fields.addAll(Arrays.asList(field));
        this.preTag = "<em color=\"red\">";
        this.postTag = "</em>";
    }

    public EsHighLight(String preTag, String postTag, @NotNull String... field) {
        Assert.notNull(field,"字段不能为空");
        this.fields = new ArrayList<>(2);
        this.fields.addAll(Arrays.asList(field));
        this.preTag = preTag;
        this.postTag = postTag;
    }

    public EsHighLight addField(String field) {
        if (this.fields == null) {
            this.fields = new ArrayList<>(2);
        }
        this.fields.add(field);
        return this;
    }


}
