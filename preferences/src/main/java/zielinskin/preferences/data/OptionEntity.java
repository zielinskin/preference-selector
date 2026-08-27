package zielinskin.preferences.data;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class OptionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;

    @ManyToOne(optional = false)
    private OptionTypeEntity optionType;

    @OneToMany(
            mappedBy = "option"
    )
    private Set<UserPreferenceEntity> preferences = new HashSet<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public OptionTypeEntity getOptionType() {
        return optionType;
    }

    public void setOptionType(OptionTypeEntity optionType) {
        this.optionType = optionType;
    }

    public Set<UserPreferenceEntity> getPreferences() {
        return preferences;
    }

    public void setPreferences(Set<UserPreferenceEntity> preferences) {
        this.preferences = preferences;
    }
}
