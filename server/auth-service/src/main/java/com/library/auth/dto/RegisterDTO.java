package com.library.auth.dto;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

/**
 * 注册请求
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Length(min = 3, max = 50, message = "用户名长度3-50位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 50, message = "密码长度6-50位")
    private String password;

    @Length(max = 20, message = "昵称最长20位")
    private String nickname;

    /** 角色，默认读者 */
    private String role = "READER";
}
