package com.sky.controller.user;

import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/user/addressBook")
@Api("地址簿相关接口")
public class AddressBookController {

    @Autowired
    private AddressBookService addressBookService;

    @ApiOperation("新增地址接口")
    @PostMapping
    public Result addAddress(@RequestBody AddressBook addressBook) {
        log.info("新增的地址信息为：{}",addressBook);
        addressBookService.addAddress(addressBook);
        return Result.success();
    }

    @ApiOperation("查看所有的地址接口")
    @GetMapping("/list")
    public Result<List<AddressBook>> getAddressList() {
        List<AddressBook> addressBookList = addressBookService.getAddressList();
        return Result.success(addressBookList);
    }

    @ApiOperation("获取默认的地址接口")
    @GetMapping("/default")
    public Result<AddressBook> getDefaultAddressBook() {
        AddressBook addressBook = addressBookService.getDefaultAddress();
        return Result.success(addressBook);
    }

    @ApiOperation("根据id修改地址接口")
    @PutMapping
    public Result updateAddressById(@RequestBody AddressBook addressBook) {
        log.info("根据id修改的地址信息为：{}",addressBook);
        addressBookService.updateAddressById(addressBook);
        return Result.success();
    }

    @DeleteMapping
    public Result deleteAddressById(@RequestParam Long id) {
        log.info("需要删除的id为：{}",id);
        addressBookService.deleteAddressById(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<AddressBook> getAddressBookId(@PathVariable Long id) {
        AddressBook addressBook = addressBookService.getAddressBookById(id);
        return Result.success(addressBook);
    }

    @PutMapping("/default")
    public Result updateDefaultAddressBook(@RequestBody AddressBook addressBook) {
        addressBookService.updateDefaultAddressBook(addressBook);
        return Result.success();
    }
}
