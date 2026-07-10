package com.bt.ecommerce.primary.controller;

import com.bt.ecommerce.primary.pojo.Item;
import com.bt.ecommerce.primary.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SitemapController {

    private final ItemRepository itemRepository;

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String generateSitemap() {


        String domain = "https://thebooks24.com";

        List<Item> items = itemRepository.findByActiveAndDeleted();

        StringBuilder sitemap = new StringBuilder();

        sitemap.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sitemap.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");

        // Home Page
        sitemap.append("<url>");
        sitemap.append("<loc>").append(domain).append("</loc>");
        sitemap.append("</url>");

        // Product Pages
        for (Item item : items) {

            String slug = createSlug(item.getTitle());

            sitemap.append("<url>");
            sitemap.append("<loc>")
                    .append(domain)
                    .append("/book/")
                    .append(slug)
                    .append("/")
//                    .append(item.getUuid())
                    .append("</loc>");

            sitemap.append("</url>");
        }
        sitemap.append("</urlset>");

        return sitemap.toString();
    }

    private String createSlug(String text) {

        return text.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("-+", "-");
    }
}