package com.loho.trpgconsole.item.presentation;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.loho.trpgconsole.item.application.ItemService;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> getItems() {
        return itemService.getActiveItems().stream()
                .map(ItemResponse::from)
                .toList();
    }

    @GetMapping("/{itemId}")
    public ItemResponse getItem(@PathVariable UUID itemId) {
        return ItemResponse.from(itemService.getItem(itemId));
    }

    @GetMapping("/prefix-effects")
    public List<PrefixEffectResponse> getPrefixEffects() {
        return itemService.getActivePrefixEffects().stream()
                .map(PrefixEffectResponse::from)
                .toList();
    }
}
