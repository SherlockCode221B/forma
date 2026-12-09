package app.forma

import android.app.Application
import app.forma.data.ProfileStore

class FormaApplication : Application() {
    val profileStore: ProfileStore by lazy { ProfileStore(this) }
}
