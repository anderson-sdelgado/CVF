package br.com.usinasantafe.cvf.lib.read

import android.os.Parcel
import android.os.Parcelable

class AidlEPC() : Parcelable {

    var id: ByteArray = ByteArray(128)
    var len: Int = 0
    var rssi: Int = 0
    var count: Int = 0

    constructor(parcel: Parcel) : this() {
        parcel.readByteArray(id)
        len = parcel.readInt()
        rssi = parcel.readInt()
        count = parcel.readInt()
    }

    fun getEpc(): String {
        if (len <= 0) {
            return ""
        }

        val size = minOf(len, id.size)

        return id
            .copyOfRange(0, size)
            .joinToString("") {
                "%02X".format(it.toInt() and 0xFF)
            }
    }

    override fun writeToParcel(
        parcel: Parcel,
        flags: Int
    ) {
        parcel.writeByteArray(id)
        parcel.writeInt(len)
        parcel.writeInt(rssi)
        parcel.writeInt(count)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<AidlEPC> {

        override fun createFromParcel(
            parcel: Parcel
        ): AidlEPC {
            return AidlEPC(parcel)
        }

        override fun newArray(
            size: Int
        ): Array<AidlEPC?> {
            return arrayOfNulls(size)
        }
    }
}