package com.pbpro.somitypro;


import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface ApiInterface {

    @FormUrlEncoded
    @POST("add_member.php")
    Call<ResponseBody> addMember(
            @Field("name") String name,
            @Field("phone") String phone,
            @Field("email") String email,
            @Field("dob") String dob,
            @Field("password") String password,
            @Field("created_by") String created_by,
            @Field("image_profile") String imageProfile, // Base64 String
            @Field("image_nid_f") String imageNidFront,   // Base64 String
            @Field("image_nid_b") String imageNidBack     // Base64 String
    );

    @FormUrlEncoded
    @POST("login.php")
    Call<ResponseBody> loginUser(
            @Field("phone") String phone,
            @Field("password") String password
    );
}
