/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dht.repositories.impl;

import com.dht.hibernatedemo.HibernateUtils;
import com.dht.pojo.Product;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.hibernate.Session;


/**
 *
 * @author admin
 */
public class ProductRepositoryImpl {
    private static final int PAGE_SIZE = 8;
    
    public List<Product> getProducts(Map<String, String> params) {
        try (Session s = HibernateUtils.getFACTORY().openSession()){
            CriteriaBuilder b = s.getCriteriaBuilder();
            CriteriaQuery<Product> query = b.createQuery(Product.class);
            
            Root root = query.from(Product.class);
            query.select(root);
            
            //loc
            if (params != null)
            {
                List<Predicate> predicate = new ArrayList<>();
                
                String kw = params.get("kw");
                if(kw != null && !kw.isEmpty())
                    predicate.add(b.like(root.get("name"), String.format("%%%s%%", kw)));
                
                String fromPrivce = params.get("fromPrice");
                if(fromPrivce != null && !fromPrivce.isEmpty())
                    predicate.add(b.greaterThanOrEqualTo(root.get("price"), fromPrivce));
                
                String toPrivce = params.get("toPrivce");
                if(toPrivce != null && !toPrivce.isEmpty())
                    predicate.add(b.lessThanOrEqualTo(root.get("price"), toPrivce));
                
                String cateId = params.get("cateId");
                if(cateId != null && !cateId.isEmpty())
                    predicate.add(b.equal(root.get("categoryId").as(Integer.class), cateId));
                query.where(predicate);
                
                String orderBy = params.get("orderBy");
                if(orderBy != null && !orderBy.isEmpty())
                    query.orderBy(b.desc(root.get(orderBy)));
                
            }
            //sap xep
            
            Query q = s.createQuery(query);
            
            //phan trang Limit offset
            if (params != null){
                String p = params.getOrDefault("page", "1");
                int page = Integer.parseInt(p);
                
                int start = (page - 1) * PAGE_SIZE;
                
                q.setMaxResults(PAGE_SIZE);
                q.setFirstResult(start);
            }
            
            return q.getResultList();
        }
    }
    public void addOrUpdate(Product p)
    {
        try (Session s = HibernateUtils.getFACTORY().openSession()) {
            s.getTransaction().begin();
            if(p.getId() != null)
                s.merge(p);
            else
                s.persist(p);
            s.getTransaction().commit();
        }
    }
}
