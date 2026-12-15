package com.complexinnovators.udgms.category.service;
import com.complexinnovators.udgms.category.entity.Category;
import com.complexinnovators.udgms.category.repository.CategoryRepository;
import com.complexinnovators.udgms.organization.entity.Organization;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
@Service
public class CategorySeedService {
    private final CategoryRepository categories;
    public CategorySeedService(CategoryRepository categories){this.categories=categories;}
    public void seed(Organization organization){
        List<String[]> defaults=List.of(new String[]{"HR","HR Documents","badge"},new String[]{"BUS","Business","briefcase"},
                new String[]{"FIN","Finance","calculator"},new String[]{"LEG","Legal","scale"},new String[]{"EDU","Education","graduation-cap"},
                new String[]{"ITS","IT and Software","monitor"},new String[]{"PER","Personal","user"},new String[]{"COR","Corporate","building"},
                new String[]{"GOV","Government-related","landmark"},new String[]{"CUS","Custom Documents","folder"});
        int order=1;
        for(String[] row:defaults) categories.save(new Category(organization.getId(),null,row[0],row[1],row[2],order++,Set.of("ALL"),true));
    }
}
