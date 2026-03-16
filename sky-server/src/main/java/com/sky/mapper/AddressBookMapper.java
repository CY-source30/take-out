package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AddressBookMapper {
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into address_book (user_id, consignee, sex, phone," +
            " province_code, province_name," +
            " city_code, city_name, district_code," +
            " district_name, detail, label, is_default) " +
            "values (#{userId}, #{consignee}, #{sex}, #{phone}, " +
            "#{provinceCode}, #{provinceName}, " +
            "#{cityCode}, #{cityName}, #{districtCode}, " +
            "#{districtName}, #{detail}, #{label}, #{isDefault})")
    void addAddress(AddressBook addressBook);

    List<AddressBook> getAddressList(Long userId);

    @Select("select * from address_book where user_id = #{userId} and is_default = 1")
    AddressBook getDefaultAddress(Long userId);

    void updateAddressById(AddressBook addressBook);

    @Delete("delete from address_book where id = #{id}")
    void deleteAddressById(Long id);

    @Select("select * from address_book where id = #{id}")
    AddressBook getAddressBookById(Long id);

    @Update("update address_book set is_default = 0 where user_id = #{userId}")
    int setAddressNotDefault(AddressBook addressBook);
}
