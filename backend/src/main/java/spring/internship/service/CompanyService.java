package spring.internship.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.internship.model.Company;

public interface CompanyService {

    Page<Company> search(String keyword, int page);

    List<Company> findAll();

    Company findById(Long id);

    Company save(Company company);

    // refusé si l'entreprise accueille un stage
    void delete(Long id);
}
