package cl.duoc.redpatrimonial.security;

import cl.duoc.redpatrimonial.model.Rol;
import cl.duoc.redpatrimonial.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Usuario autenticado. Se inyecta en los controladores con @AuthenticationPrincipal. */
public class AppUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final Rol rol;
    private final Long recintoId;
    private final boolean activo;

    public AppUserDetails(Usuario u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.password = u.getPassword();
        this.rol = u.getRol();
        this.recintoId = u.getRecinto() != null ? u.getRecinto().getId() : null;
        this.activo = u.isActivo();
    }

    public Long getId() { return id; }
    public Rol getRol() { return rol; }
    public Long getRecintoId() { return recintoId; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isEnabled() { return activo; }
}
