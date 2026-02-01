package com.projetToken.users.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTAuthorizationFilter extends OncePerRequestFilter{

	//l'objectif : extraire le token du request et verifier son authenticité
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		String jwt = request.getHeader("Authorization");
		
		if(jwt == null || !jwt.startsWith(SecParams.PREFIX)) {
			//passer au filter suivant 
			filterChain.doFilter(request, response);
			return;
		}
		
		//verifier l'authenticité de mon jwt
		
		JWTVerifier verifier = JWT.require(Algorithm.HMAC256(SecParams.SECRET)).build();
		
		//enlever les 7 premier caractere du jwt "Bearer "
		jwt = jwt.substring(SecParams.PREFIX.length());
		
		//decoder mon token 
		DecodedJWT decodedJWt = verifier.verify(jwt);
		
		//extraire les information de mon token
		String username = decodedJWt.getSubject();
		
		//les roles de user 
		List<String> roles = decodedJWt.getClaims().get("roles").asList(String.class);//liste des string
		
		//parcourir liste roles et construire une autre collection de grantedAuthority
		Collection <GrantedAuthority> authorities = new ArrayList<>();
		
		for(String r:roles) {
			authorities.add(new SimpleGrantedAuthority(r));
		
		//transmettre les informations (username et roles) a springsecurity 
			
		UsernamePasswordAuthenticationToken user =
				new UsernamePasswordAuthenticationToken(username, null, authorities);
		
		//MAJ contexte SpringSecurity
		SecurityContextHolder.getContext().setAuthentication(user);
		
		//passer au filter suivant
		filterChain.doFilter(request, response);
		}
	}

}
