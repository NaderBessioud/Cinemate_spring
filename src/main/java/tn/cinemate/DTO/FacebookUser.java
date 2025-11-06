package tn.cinemate.DTO;

import lombok.Data;

@Data
public class FacebookUser {
    private String id;
    private String name;
    private String email;
    private Picture picture;

    @Data
    public static class Picture {
        private PictureData data;

        @Data
        public static class PictureData {
            private String url;
        }
    }
}
