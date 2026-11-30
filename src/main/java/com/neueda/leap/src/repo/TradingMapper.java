package com.neueda.leap.src.repo;

import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.DTOs.CustomerResponse;
import com.neueda.leap.src.Enums.AccountStatusEnum;
import com.neueda.leap.src.Enums.RoleEnum;

import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface TradingMapper {
    //This is where the actual psql queries go, also need the same functions from the Trading Repository interface
    //its possible we will  need MULTIPLE mapper interfaces AND repository Interfaces for the different tables
    // or just make one massive interface ?
    //will focus just on the customer table for dev purposes

    @Results(id = "CustomerResultMap", value = {
            @Result(property = "clientId", column = "user_id", id = true),
            @Result(property = "firstName", column = "first_name", id = true),
            @Result(property = "lastName", column = "last_name", id = true),
            @Result(property = "email", column = "email", id = true),
            @Result(property = "password", column = "user_password", id = true),
            @Result(property = "role", column = "user_role", id = true),
            @Result(property = "cash", column = "cash", id = true),
            @Result(property = "createdAt", column = "created_at", id = true),
            @Result(property = "accountStatus", column = "user_status", id = true),
    })

    @Select("SELECT * FROM users")
    public List<Customer> getAllCustomers();

    // FIGURE OUT HOW TO HASH PASSWORDS
    // @Insert("INSERT INTO customers (first_name, last_name, email, password)" +
    // "VALUES (#{firstName}, #{lastName}, #{email}, #{password})")
    // @Options(useGeneratedKeys = true, keyProperty = "customerId,createdAt", keyColumn = "customer_id,created_at")
    // CustomerResponse createCustomer(CustomerRequest request);

    @Select("""
    INSERT INTO users (first_name, last_name, email, user_password, user_role, cash)
    VALUES (#{firstName}, #{lastName}, #{email}, #{password}, #{role}, #{cash})
    RETURNING *
    """)
    Customer createCustomer(CustomerRequest request);

    // @Select("""
    // INSERT INTO users (first_name, last_name, email, user_password, user_role, cash)
    // VALUES (#{firstName}, #{lastName}, #{email}, #{password}, #{role}, #{cash})
    // RETURNING user_id AS "customerId",
    //           email,
    //           user_password,
    //           user_role AS "role",
    //           cash AS "cash",
    //           created_at AS "createdAt",
    //           user_status AS "accountStatus"
    // """)
    // CustomerResponse createCustomer(CustomerRequest request);

    @Select("""
        SELECT * FROM users WHERE user_id = #{id}
    """)
    Customer getCustomerById(int id);

    @Select("""
        SELECT * FROM users WHERE email = #{email}
        """)
    @ConstructorArgs({
            @Arg(column = "user_id", javaType = int.class),
            @Arg(column = "first_name", javaType = String.class),
            @Arg(column = "last_name", javaType = String.class),
            @Arg(column = "email", javaType = String.class),
            @Arg(column = "user_password", javaType = String.class),
            @Arg(column = "user_role", javaType = RoleEnum.class),
            @Arg(column = "cash", javaType = Double.class),
            @Arg(column = "created_at", javaType = java.sql.Timestamp.class),
            @Arg(column = "user_status", javaType = AccountStatusEnum.class),
    })
    Customer getCustomerByEmail(String email);

    @Select("""
        UPDATE users
        SET user_password = #{password}
        WHERE email = #{email}
        RETURNING *
        """)
    @ConstructorArgs({
            @Arg(column = "user_id", javaType = int.class),
            @Arg(column = "first_name", javaType = String.class),
            @Arg(column = "last_name", javaType = String.class),
            @Arg(column = "email", javaType = String.class),
            @Arg(column = "user_password", javaType = String.class),
            @Arg(column = "user_role", javaType = RoleEnum.class),
            @Arg(column = "cash", javaType = Double.class),
            @Arg(column = "created_at", javaType = java.sql.Timestamp.class),
            @Arg(column = "user_status", javaType = AccountStatusEnum.class),
    })
    Customer resetCustomerPassword(@Param("email") String email, @Param("password") String password);

    @Select("""
        UPDATE users
        SET user_status = #{status}
        WHERE user_id = #{userId}
        RETURNING *
        """)
    Customer changeAccountStatus(int userId, AccountStatusEnum status);

    @Select("""
        UPDATE users
        SET cash = cash - (#{quantity} * #{price})
        WHERE user_id = #{userId}
          AND cash >= (#{quantity} * #{price})
        RETURNING user_id AS "customerId",
                  first_name AS "firstName",
                  last_name AS "lastName",
                  email,
                  user_role AS "role",
                  cash AS "cash",
                  created_at AS "createdAt",
                  user_status AS "accountStatus"
        """)
    CustomerResponse deductCash(@Param("userId") int userId, @Param("quantity") int quantity, @Param("price") Double price);

    @Select("""
        UPDATE users
        SET cash = cash + (#{quantity} * #{price})
        WHERE user_id = #{userId}
        RETURNING user_id AS "customerId",
                  first_name AS "firstName",
                  last_name AS "lastName",
                  email,
                  user_role AS "role",
                  cash AS "cash",
                  created_at AS "createdAt",
                  user_status AS "accountStatus"
        """)
    CustomerResponse addCash(@Param("userId") int userId, @Param("quantity") int quantity, @Param("price") Double price);
}
