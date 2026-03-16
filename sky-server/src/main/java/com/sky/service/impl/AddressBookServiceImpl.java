package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private AddressBookService addressBookService;

    @Override
    public void addAddress(AddressBook addressBook) {
        log.info("新增的地址信息为：{}",addressBook);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(0);
        addressBookMapper.addAddress(addressBook);
    }

    @Override
    public List<AddressBook> getAddressList() {
        Long useId = BaseContext.getCurrentId();
        return addressBookMapper.getAddressList(useId);
    }

    @Override
    public AddressBook getDefaultAddress() {
        Long userId = BaseContext.getCurrentId();
        return addressBookMapper.getDefaultAddress(userId);
    }

    @Override
    public void updateAddressById(AddressBook addressBook) {
        addressBookMapper.updateAddressById(addressBook);
    }

    @Override
    public void deleteAddressById(Long id) {
        addressBookMapper.deleteAddressById(id);
    }

    @Override
    public AddressBook getAddressBookById(Long id) {
        return addressBookMapper.getAddressBookById(id);
    }

    @Override
    @Transactional(rollbackFor =  Exception.class)
    public void updateDefaultAddressBook(AddressBook addressBook) {
        // 首先需要把该用户所有地址设置为 非默认地址
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(0);
        int row = addressBookMapper.setAddressNotDefault(addressBook);
        if (row > 0) {
            // 把当前地址设置为默认地址
            addressBook.setIsDefault(1);
            addressBookMapper.updateAddressById(addressBook);
        }
    }
}
