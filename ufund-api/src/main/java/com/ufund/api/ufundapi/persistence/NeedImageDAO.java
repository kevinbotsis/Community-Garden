package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

/**
 * Persistence interface for the image filenames
 */
public interface NeedImageDAO {

    /** Returns the saved filename for the givenneed id */
    String getImageFilename(long needId) throws IOException;

    /** Persists a image filename */
    void saveImageFilename(long needId, String filename) throws IOException;

    /** Returns true the need has an image */
    boolean hasImage(long needId) throws IOException;
}
