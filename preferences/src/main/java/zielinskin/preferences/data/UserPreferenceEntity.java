package zielinskin.preferences.data;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_user_preference_user_option",
        columnNames = {"user_id", "option_id"}
))
public class UserPreferenceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer preferenceValue;
    private Boolean necessary;

    @ManyToOne(optional = false)
    @JoinColumn(name = "option_id", nullable = false)
    private OptionEntity option;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPreferenceValue() {
        return preferenceValue;
    }

    public void setPreferenceValue(Integer preferenceValue) {
        this.preferenceValue = preferenceValue;
    }

    public Boolean getNecessary() {
        return necessary;
    }

    public void setNecessary(Boolean necessary) {
        this.necessary = necessary;
    }

    public OptionEntity getOption() {
        return option;
    }

    public void setOption(OptionEntity option) {
        this.option = option;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }
}
