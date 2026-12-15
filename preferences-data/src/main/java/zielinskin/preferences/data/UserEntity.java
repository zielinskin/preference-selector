package zielinskin.preferences.data;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;

    @OneToMany(mappedBy = "user")
    private Set<UserPreferenceEntity> preferences = new HashSet<>();

    @ManyToMany(mappedBy = "users")
    private Set<OptionSelectionResultEntity> selectionResults = new HashSet<>();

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

    public Set<UserPreferenceEntity> getPreferences() {
        return preferences;
    }

    public void setPreferences(Set<UserPreferenceEntity> preferences) {
        this.preferences = preferences;
    }

    public Set<OptionSelectionResultEntity> getSelectionResults() {
        return selectionResults;
    }

    public void setSelectionResults(Set<OptionSelectionResultEntity> selectionResults) {
        this.selectionResults = selectionResults;
    }
}
