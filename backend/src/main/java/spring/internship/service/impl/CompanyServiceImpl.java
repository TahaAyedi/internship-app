package spring.internship.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.internship.exception.BusinessException;
import spring.internship.exception.NotFoundException;
import spring.internship.model.Company;
import spring.internship.repository.CompanyRepository;
import spring.internship.repository.InternshipRepository;
import spring.internship.service.CompanyService;

@Service
@Transactional
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository, InternshipRepository internshipRepository) {
        this.companyRepository = companyRepository;
        this.internshipRepository = internshipRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Company> search(String keyword, int page) {
        return companyRepository.findByNameContainingIgnoreCase(Paging.keyword(keyword), Paging.of(page, "name"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Company> findAll() {
        return companyRepository.findAll(Sort.by("name"));
    }

    @Override
    @Transactional(readOnly = true)
    public Company findById(Long id) {
        return companyRepository.findById(id).orElseThrow(() -> new NotFoundException("Company not found"));
    }

    // id null = nouvelle entreprise, sinon modification
    @Override
    public Company save(Company company) {
        Company target = company.getId() == null ? new Company() : findById(company.getId());
        target.setName(company.getName());
        target.setAddress(company.getAddress());
        target.setContactName(company.getContactName());
        target.setContactEmail(company.getContactEmail());
        return companyRepository.save(target);
    }

    @Override
    public void delete(Long id) {
        Company company = findById(id);
        if (internshipRepository.existsByCompanyId(id)) {
            throw new BusinessException("This company hosts an internship. Delete or change the internship first");
        }
        companyRepository.delete(company);
    }
}
