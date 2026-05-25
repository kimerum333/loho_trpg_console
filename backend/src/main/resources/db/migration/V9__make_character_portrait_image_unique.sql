create unique index ux_characters_portrait_image_id
    on characters (portrait_image_id)
    where portrait_image_id is not null;
