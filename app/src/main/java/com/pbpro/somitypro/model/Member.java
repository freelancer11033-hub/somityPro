package com.pbpro.somitypro.model;

import java.io.Serializable;

public class Member implements Serializable {
    private String name, phone, role, status, member_id, nid_number;
    private String p_division, p_district, p_upazila, p_village;
    private String w_division, w_district, w_upazila, w_area_name;
    private String profile_pic, nid_front, nid_back;

    public Member(String name, String phone, String role, String status, String member_id, String nid_number, String p_division, String p_district, String p_upazila, String p_village, String w_division, String w_district, String w_upazila, String w_area_name, String profile_pic, String nid_front, String nid_back) {
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.status = status;
        this.member_id = member_id;
        this.nid_number = nid_number;
        this.p_division = p_division;
        this.p_district = p_district;
        this.p_upazila = p_upazila;
        this.p_village = p_village;
        this.w_division = w_division;
        this.w_district = w_district;
        this.w_upazila = w_upazila;
        this.w_area_name = w_area_name;
        this.profile_pic = profile_pic;
        this.nid_front = nid_front;
        this.nid_back = nid_back;
    }

    // Getters
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public String getMemberId() { return member_id; }
    public String getNidNumber() { return nid_number; }
    public String getP_Division() { return p_division; }
    public String getP_District() { return p_district; }
    public String getP_Upazila() { return p_upazila; }
    public String getP_Village() { return p_village; }
    public String getW_Division() { return w_division; }
    public String getW_District() { return w_district; }
    public String getW_Upazila() { return w_upazila; }
    public String getW_AreaName() { return w_area_name; }
    public String getProfilePic() { return profile_pic; }
    public String getNidFront() { return nid_front; }
    public String getNidBack() { return nid_back; }
}