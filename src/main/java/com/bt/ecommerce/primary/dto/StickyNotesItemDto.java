package com.bt.ecommerce.primary.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StickyNotesItemDto extends AbstractDto{
    @Getter
    @Setter
    public static class SaveStickyNotesItem extends Save{
        private String title;
    }
    @Getter
    @Setter
    public static class UpdateStickyNotesItem extends Update{
        private String title;
    }
    @Getter
    @Setter
    public static class DetailStickyNotesItem extends Detail{
        private String title;
    }
}
