package dev.faat.config

import com.sun.javafx.fxml.PropertyNotFoundException
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.util.*
import kotlin.io.inputStream
import kotlin.io.use
import kotlin.text.endsWith
import kotlin.text.lowercase

/**
 * A utility class for managing properties files.
 * This class provides methods to read, write, and delete key-value pairs
 * from a specified properties file. It supports flexible initialization
 * through its companion object's factory methods.
 *
 * @param fullFilePath The complete absolute or relative path to the properties file,
 * including its name and extension (e.g., "src/main/resources/config.properties").
 */
class PropMng(private val fullFilePath: String) {

    constructor(
        customPath: String = DEFAULT_BASE_PATH,
        fileName: String
    ) : this("$customPath${File.separator}${fileName.formatFileName()}")

    private val properties = Properties()

    init {
        load()
    }

    /**
     * Loads properties from the file specified by `fullFilePath` into memory.
     * If the file does not exist, a warning is printed,
     * and an empty set of properties is used.
     */
    @Synchronized
    fun load() {
        val file = File(fullFilePath)
        properties.clear()
        if (file.exists() && file.isFile) {
            file.inputStream().use {
                properties.load(it)
                println("Successfully loaded properties from: ${file.absolutePath}")
            }
        } else {
            // Optional: Log a warning if the file doesn't exist on initialization
            println("Warning: Properties file '$fullFilePath' not found during initialization. A new one will be created on save.")
        }
    }

    /**
     * Reads the value associated with the given key from the properties.
     *
     * @param key The key of the property to read.
     * @return The string value associated with the key.
     * @throws PropertyNotFoundException if the specified key is missing.
     */
    @Synchronized
    @Throws(PropertyNotFoundException::class)
    fun readValue(key: String): String = properties.getProperty(key)
        ?: throw PropertyNotFoundException("Property with key '$key' not found in '$fullFilePath'")

    /**
     * Reads the value associated with the given key from the properties,
     * returning a default value if the key is not found.
     *
     * @param key The key of the property to read.
     * @param defaultValue The default string value to return if the key is not found.
     * @return The string value associated with the key, or the defaultValue if the key is absent.
     */
    @Synchronized
    fun readValueOrDefault(key: String, defaultValue: String): String = properties.getProperty(key, defaultValue)

    /**
     * Sets or updates a property with the given key and value.
     * The changes are immediately saved back to the properties file.
     *
     * @param key The key of the property to set.
     * @param value The new string value for the property.
     * @param comment An optional comment to be added to the properties file when saving.
     */
    @Synchronized
    fun setValue(key: String, value: String, comment: String? = null) {
        properties.setProperty(key, value)
        save(comment)
    }

    /**
     * Deletes a property with the given key from the properties.
     * The changes are immediately saved back to the properties file.
     *
     * @param key The key of the property to delete.
     * @param comment An optional comment to be added to the properties file when saving.
     */
    @Synchronized
    fun deleteValue(key: String, comment: String? = null) {
        properties.remove(key)
        save(comment)
    }

    /**
     * Saves the current set of properties to the `fullFilePath`.
     *
     * @param comment An optional comment to be written at the top of the properties file.
     */
    @Synchronized
    @Throws(FileNotFoundException::class)
    private fun save(comment: String? = null) =
        FileOutputStream(fullFilePath).use {
            properties.store(it, comment)
        }

    /**
     * Companion object for creating `PropMng` instances using various factory methods.
     */
    companion object {
        private const val DEFAULT_FILE_EXTENSION = ".properties"
        private const val DEFAULT_BASE_PATH = "src/main/resources"

        /**
         * An extension function to ensure a filename has the default properties extension.
         * If the filename already ends with the default extension (case-insensitive),
         * it's returned as is.
         * Otherwise, the default extension is appended.
         */
        private fun String.formatFileName(): String =
            if (!this.lowercase(Locale.getDefault())
                    .endsWith(DEFAULT_FILE_EXTENSION)
            ) {
                this + DEFAULT_FILE_EXTENSION
            } else {
                this
            }
    }
}