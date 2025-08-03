package com.example.movieapi;

import com.example.movieapi.entity.Movie;
import com.example.movieapi.entity.User;
import com.example.movieapi.repository.MovieRepository;
import com.example.movieapi.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class MovieapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MovieapiApplication.class, args);
	}

	@Bean
	public CommandLineRunner initData(MovieRepository movieRepo, UserRepository userRepo, PasswordEncoder passwordEncoder) {
		return args -> {
			// 添加示例电影数据
			if (movieRepo.count() == 0) {
				Movie movie1 = new Movie();
				movie1.setTitle("肖申克的救赎");
				movie1.setDescription("两个被囚禁的男人在多年间建立了深厚的友谊，通过共同的善行找到了慰藉和最终的救赎。");
				movie1.setReleaseDate("1994");
				movie1.setPosterUrl("https://example.com/poster1.jpg");
				movieRepo.save(movie1);

				Movie movie2 = new Movie();
				movie2.setTitle("阿甘正传");
				movie2.setDescription("一个智商不高但心地善良的人见证了20世纪美国历史上的一些重大事件。");
				movie2.setReleaseDate("1994");
				movie2.setPosterUrl("https://example.com/poster2.jpg");
				movieRepo.save(movie2);
			}

			// 添加测试用户
			if (!userRepo.existsByUsername("testuser")) {
				User user = new User();
				user.setUsername("testuser");
				user.setPassword(passwordEncoder.encode("password123"));
				user.setRole("USER");
				userRepo.save(user);
			}
		};
	}
}