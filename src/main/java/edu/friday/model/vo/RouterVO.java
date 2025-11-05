package edu.friday.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RouterVO {
    private String name;
    private String path;
    private String hidden;
    private String redirect;
    private String component;
    private Boolean alwaysShow;
    private MetaVO meta;
    private List<RouterVO> children;

}
