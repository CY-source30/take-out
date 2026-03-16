package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {
    void addAddress(AddressBook addressBook);

    List<AddressBook> getAddressList();

    AddressBook getDefaultAddress();

    void updateAddressById(AddressBook addressBook);

    void deleteAddressById(Long id);

    AddressBook getAddressBookById(Long id);

    void updateDefaultAddressBook(AddressBook addressBook);
}
