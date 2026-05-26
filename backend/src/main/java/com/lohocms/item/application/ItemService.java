package com.lohocms.item.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lohocms.common.exception.NotFoundException;
import com.lohocms.item.domain.Item;
import com.lohocms.item.domain.ItemRepository;
import com.lohocms.item.domain.PrefixEffect;
import com.lohocms.item.domain.PrefixEffectRepository;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final PrefixEffectRepository prefixEffectRepository;

    public ItemService(ItemRepository itemRepository, PrefixEffectRepository prefixEffectRepository) {
        this.itemRepository = itemRepository;
        this.prefixEffectRepository = prefixEffectRepository;
    }

    @Transactional(readOnly = true)
    public List<Item> getActiveItems() {
        return itemRepository.findActiveDetailed();
    }

    @Transactional(readOnly = true)
    public Item getItem(UUID itemId) {
        return itemRepository.findDetailedById(itemId)
                .orElseThrow(() -> new NotFoundException("item not found"));
    }

    @Transactional(readOnly = true)
    public List<PrefixEffect> getActivePrefixEffects() {
        return prefixEffectRepository.findByActiveTrueOrderByDisplayOrderAscNameAsc();
    }
}
