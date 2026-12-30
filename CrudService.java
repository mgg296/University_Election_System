package com.studentunion.service;
import com.studentunion.data.AppException;
import java.util.List;
public interface CrudService {
    List<String[]> list(String search) throws AppException;
    void add(String[] v) throws AppException;
    void update(String[] v) throws AppException;
    void delete(String id) throws AppException;
}
