package com.salmanalarafat.glassicons;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;
public class SimpleProvider extends ContentProvider{
 public boolean onCreate(){return true;}
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  File f=new File(new File(getContext().getCacheDir(),"requests"),uri.getLastPathSegment());
  return ParcelFileDescriptor.open(f,ParcelFileDescriptor.MODE_READ_ONLY);}
 public String getType(Uri u){return u.toString().endsWith(".apk")?"application/vnd.android.package-archive":"application/zip";}
 public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;}
 public Uri insert(Uri u,ContentValues v){return null;}
 public int delete(Uri u,String s,String[] a){return 0;}
 public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
}
