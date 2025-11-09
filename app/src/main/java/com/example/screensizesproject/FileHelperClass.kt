package com.example.screensizesproject

import android.content.Context
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class FileHelperClass {
    val FILENAME = "listinfo.dat"

    fun writeData(itemList:ArrayList<String>,context:Context){

        var fos: FileOutputStream = context.openFileOutput(FILENAME,Context.MODE_PRIVATE)
        var oas = ObjectOutputStream(fos)
        oas.writeObject(itemList)
        oas.close()

    }

    fun readData(context: Context):ArrayList<String>{
        var itemList:ArrayList<String>

        try {
            var fis: FileInputStream = context.openFileInput(FILENAME)
            var ois = ObjectInputStream(fis)
            itemList = ois.readObject() as ArrayList<String>
        }
        catch (e : FileNotFoundException){
            itemList = ArrayList<String>()
        }

        return itemList
    }
}