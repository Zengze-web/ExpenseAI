package com.intelligentaudi.project.common.config;

import com.intelligentaudi.project.common.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeRequests()
                .antMatchers(
                        "/",
                        "/index.html",
                        "/favicon.ico",
                        "/assets/**",
                        "/*.js",
                        "/*.css",
                        "/*.png",
                        "/*.svg",
                        "/*.ico")
                .permitAll()
                .antMatchers("/doc.html", "/swagger-ui.html", "/v3/api-docs/**", "/swagger-resources/**", "/webjars/**")
                .permitAll()
                .antMatchers("/user/login", "/user/register")
                .permitAll()
                .antMatchers(HttpMethod.DELETE, "/user/*").hasRole("admin")
                .antMatchers(HttpMethod.PUT, "/user/*/status").hasRole("admin")
                .antMatchers(HttpMethod.GET, "/department/**").hasAnyRole("admin", "finance", "user")
                .antMatchers(HttpMethod.POST, "/department/**").hasRole("admin")
                .antMatchers(HttpMethod.PUT, "/department/**").hasRole("admin")
                .antMatchers(HttpMethod.DELETE, "/department/**").hasRole("admin")
                .antMatchers(HttpMethod.GET, "/workflow/enabled").authenticated()
                .antMatchers(HttpMethod.GET, "/audit/**").hasAnyRole("admin", "finance", "user")
                .antMatchers("/workflow-match/**").hasRole("admin")
                .antMatchers(HttpMethod.POST, "/rag/ingest").hasRole("admin")
                .antMatchers(HttpMethod.DELETE, "/rag/doc/**").hasRole("admin")
                .antMatchers("/rag/**").hasAnyRole("admin", "finance", "user")
                .antMatchers("/workflow/**", "/workflow-node/**")
                .hasRole("admin")
                .antMatchers("/statistics/**", "/approval/**")
                .hasAnyRole("admin", "finance")
                .antMatchers("/expense/**", "/user/**")
                .hasAnyRole("admin", "finance", "user")
                .anyRequest().authenticated()
                .and()
                .formLogin().disable()
                .httpBasic().disable();
    }
}
