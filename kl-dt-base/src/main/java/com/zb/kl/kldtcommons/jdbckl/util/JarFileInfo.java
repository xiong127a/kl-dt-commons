
package com.zb.kl.kldtcommons.jdbckl.util;

import java.io.IOException;
import java.util.jar.JarFile;

/**
 * jar格式文件
 *
 * @author wyt
 */
public class JarFileInfo implements AutoCloseable {

  public final JarFile jarFile;
  public final String jarFileUrl;
  public final String rootEntryPath;

  public JarFileInfo(JarFile jarFile, String jarFileUrl, String rootEntryPath) {
    this.jarFile = jarFile;
    this.jarFileUrl = jarFileUrl;
    this.rootEntryPath = rootEntryPath;
  }

  @Override
  public void close() throws IOException {
    if (jarFile != null) {
      jarFile.close();
    }
  }
}
