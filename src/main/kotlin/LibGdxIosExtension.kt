abstract class LibGdxIosExtension {
    abstract var mainClass: String
    var iosSignIdentity: String? = null
    var iosProvisioningProfile: String? = null
    var isIosSkipSigning: Boolean = false
    var archs: String = "arm64"
}
