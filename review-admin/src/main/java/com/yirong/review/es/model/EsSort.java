package com.yirong.review.es.model;

import lombok.Getter;
import lombok.Setter;
import org.elasticsearch.search.sort.SortOrder;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 排序对象封装
 *
 * @author cyf
 */
@Getter
@Setter
public class EsSort {
    private List<Sort> sorts = null;

    public EsSort addSort(String field, SortOrder order){
        if(sorts == null){
            sorts = new ArrayList<>();
        }
        sorts.add(new EsSort.Sort(field,order));
        return this;
    }

    public EsSort(String field, SortOrder order) {
        this.addSort(field,order);
    }

    public static class Sort implements Serializable {
        private static final long serialVersionUID = 7499058617200477741L;
        private final SortOrder order;
        private final String field;

        public Sort(String field,SortOrder order) {
            this.order = order;
            this.field = field;
        }

        public SortOrder getOrder() {
            return order;
        }

        public String getField() {
            return field;
        }
    }
}
