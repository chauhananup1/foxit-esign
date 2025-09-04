package xyz.core.createdocuments.domain

data class GetAllEmailGroupsData(
    val allEmailGroups: List<AllEmailGroup>
)

data class AllEmailGroup(
    val companyId: Int,
    val dateCreated: Long,
    val groupDesc: String,
    val groupId: Int,
    val groupName: String,
    val parties: List<Party>
)

data class Party(
    val emailId: String,
    val firstName: String,
    val lastName: String
)