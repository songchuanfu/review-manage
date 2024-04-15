package com.yirong.csp.admin.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * 机构单位实体类
 *
 * @ClassName: OrgCompanyVo
 * @Description:TODO(菜单资源Vo)
 * @author: linj
 * @date: 2022/07/14
 *
 */
@Data
public class OrgCompanyVo {

    @ApiModelProperty(value = "组织id")
    private String orgId;//组织编码

    @ApiModelProperty(value = "组织编码")
    private String orgCode;//组织编码

    @ApiModelProperty(value = "机构名称")
    private String orgName;//组织机构名称

    @ApiModelProperty(value = "机构简称")
    private String shortName;//简称

    @ApiModelProperty(value = "单位级别,1：省级；2：地市；3：县级")
    private String companyLevel;//单位级别

    @ApiModelProperty(value = "单位性质,1：分部；2：直属单位；3：省公司;4:基层单位")
    private String companyClass;//单位性质

    @ApiModelProperty(value = "单位类别,0：金融单位；1：产业单位；2：英大传媒；3：国际公司；4：省市公司")
    private String companyType;//单位类别

    @ApiModelProperty(value = "单位code")
    private String companyCode;

    @ApiModelProperty(value = "单位id")
    private String companyId;

    @ApiModelProperty(value = "所属单位")
    private String companyName;

    @ApiModelProperty(value = "省份id")
    private String province;

    @ApiModelProperty(value = "省份code")
    private String provinceCode;

    @ApiModelProperty(value = "市级id")
    private String city;

    @ApiModelProperty(value = "市级code")
    private String cityCode;

    @ApiModelProperty(value = "区县id")
    private String country;

    @ApiModelProperty(value = "区县Code")
    private String countryCode;

    @ApiModelProperty(value = "所属省份")
    private String provinceName;

    @ApiModelProperty(value = "所属市级")
    private String cityName;

    @ApiModelProperty(value = "所属县级")
    private String countryName;
}
