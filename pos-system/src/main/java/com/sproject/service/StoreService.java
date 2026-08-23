package com.sproject.service;

import com.sproject.domain.StoreStatus;
import com.sproject.exceptions.UserException;
import com.sproject.modal.Store;
import com.sproject.modal.User;
import com.sproject.payload.dto.StoreDTO;

import java.util.List;

public interface StoreService {

 StoreDTO createStore(StoreDTO storeDTO, User user);
 StoreDTO getStoreById(Long id) throws Exception;
 List<StoreDTO> getAllStores();
 Store getStoreByAdmin() throws UserException;
 StoreDTO updateStore(Long id, StoreDTO storeDTO) throws Exception;
 void deleteStore(Long id) throws UserException;
 StoreDTO addStore(StoreDTO storeDTO);
 StoreDTO getStoreByEmployee() throws UserException;

 StoreDTO moderateStore(Long id, StoreStatus status) throws Exception;

}
