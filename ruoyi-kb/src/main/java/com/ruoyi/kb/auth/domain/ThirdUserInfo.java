package com.ruoyi.kb.auth.domain;

public class ThirdUserInfo {
    private String provider;
    private String openId;
    private String unionId;
    private String externalUserId;
    private String externalUnionId;
    private String nickname;
    private String avatar;
    private String mobile;
    private String email;
    private boolean mock;

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getOpenId() { return openId; }
    public void setOpenId(String openId) { this.openId = openId; }
    public String getUnionId() { return unionId; }
    public void setUnionId(String unionId) { this.unionId = unionId; }
    public String getExternalUserId() { return externalUserId; }
    public void setExternalUserId(String externalUserId) { this.externalUserId = externalUserId; }
    public String getExternalUnionId() { return externalUnionId; }
    public void setExternalUnionId(String externalUnionId) { this.externalUnionId = externalUnionId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isMock() { return mock; }
    public void setMock(boolean mock) { this.mock = mock; }
}
