package com.course.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WithdrawRequest {
	
    @NotNull(message = "Số tiền không được để trống")
    @Min(value = 1000, message = "Số tiền rút phải lớn hơn hoặc bằng 1000")
    private Double amount;

    @NotBlank(message = "Tên chủ tài khoản không được để trống")
    @Size(max = 255, message = "Tên chủ tài khoản tối đa 255 ký tự")
    private String accountHolder;

    @NotBlank(message = "Số tài khoản ngân hàng không được để trống")
    @Size(max = 20, message = "Số tài khoản ngân hàng tối đa 20 ký tự")
    private String accountBankNumber;

    @NotBlank(message = "Tên ngân hàng không được để trống")
    @Size(max = 255, message = "Tên ngân hàng tối đa 255 ký tự")
    private String bankName;

    @NotNull(message = "AccountId không được để trống")
    private Integer accountId;
}
