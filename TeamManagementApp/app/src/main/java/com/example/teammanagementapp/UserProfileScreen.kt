package com.example.teammanagementapp

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.camera.core.CameraSelector
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiPeople
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarHalf
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.teammanagementapp.login.GoogleSignInManager
import com.example.teammanagementapp.login.LoginScreen
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.ReviewModel
import com.example.teammanagementapp.models.TaskModel
import com.example.teammanagementapp.models.TaskPersonModel
import com.example.teammanagementapp.models.TeamModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.example.teammanagementapp.utils.colorFromHex
import com.example.teammanagementapp.utils.extractInitials
import com.example.teammanagementapp.utils.getRandomColor
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt


enum class Layouts {
    Default,
    Edit,
    Camera
}

@Composable
fun RatingBar(
    modifier: Modifier = Modifier,
    rating: Float = 0.0f,
    stars: Int = 5,
    starsColor: Color = Color(0xFFFFCA28),
) {
    val filledStars = floor(rating).toInt()
    val unfilledStars = (stars - ceil(rating)).toInt()
    val halfStar = !(rating.rem(1).equals(0.0f))
    Row(modifier = modifier) {
        repeat(filledStars) {
            Icon(imageVector = Icons.Outlined.Star, contentDescription = null, tint = starsColor)
        }
        if (halfStar)
            Icon(
                imageVector = Icons.Outlined.StarHalf,
                contentDescription = null,
                tint = starsColor
            )
        repeat(unfilledStars) {
            Icon(
                imageVector = Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = starsColor
            )
        }
    }
}

class ProfileViewModel(val model: TeamManagementModel) : ViewModel() {


    val teamPeople = model.getTeamPersons()
    val people = model.getPersons()
    val tasksAssignees = model.getTaskPerson()
    val allReviews = model.getReviews()
    val allTeams = model.getTeams()
    val allTasks = model.getTasks()
    val me = model.curr_profile


    fun uploadPersonImageAndSaveData(imageUri: Uri, person: PersonModel) {
        viewModelScope.launch {
            model.uploadImageToFirebaseStorage(imageUri){ imageUrl ->
                model.savePersonWithImage(person, imageUrl)
            }
        }
    }
    fun setImageNull(person: PersonModel) {
        viewModelScope.launch {
            model.setPersonImageNull(person)
        }
    }


    var isEditing by mutableStateOf(false)

    var ly by mutableStateOf(Layouts.Default)
        private set
    var imageUri by mutableStateOf<Uri?>(null)
        private set
    var numJoinedTeams by mutableIntStateOf(3)
        private set

    var completedTasks by mutableIntStateOf(27)
        private set

    var addReview by mutableStateOf(false)

    var avgRating by mutableStateOf(4.5f)
        private set

    var colorProfile by mutableStateOf(getRandomColor())
        private set

    fun setColorProfileValue() {
        colorProfile = getRandomColor()
    }

    fun setColorValue(color: Color) {
        colorProfile = color
    }


    var lensFacing by mutableStateOf(CameraSelector.LENS_FACING_FRONT)
        private set

    fun flipCamera() {
        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
    }


    var logoutUUID by mutableStateOf("")
        private set
    fun setLogoutUUIDValue(){
        logoutUUID = UUID.randomUUID().toString()
    }

    fun default() {
        isEditing = false
        ly = Layouts.Default
    }

    fun edit() {
        ly = Layouts.Edit
    }

    fun camera() {
        ly = Layouts.Camera
    }
    
    fun setImage(newImage: Uri?, me:PersonModel){
        if (newImage != null) {
            uploadPersonImageAndSaveData(newImage, me)
        }
    }

    var nickName by mutableStateOf("Carlo")
        private set

    fun setNickNameValue(value: String) {
        this.nickName = value
    }

    var nickNameError by mutableStateOf("")
        private set

    fun setNickNameErrorValue(value: String) {
        this.nickNameError = value
    }

    private fun checkNickName(value: String) {
        if (value.isBlank())
            this.nickNameError = "Nickname should not be blank"
        else
            this.nickNameError = ""
    }

    var location by mutableStateOf("Torino")
        private set

    fun setLocationValue(value: String) {
        this.location = value
    }

    var locationError by mutableStateOf("")
        private set

    fun setLocationErrorValue(value: String) {
        this.locationError = value
    }

    private fun checkLocation(value: String) {
        if (value.isBlank())
            this.locationError = "Location should not be blank"
        else
            this.locationError = ""
    }

    var name by mutableStateOf("Carlo")
        private set

    fun setNameValue(value: String) {
        this.name = value
    }

    var nameError by mutableStateOf("")
        private set

    fun setNameErrorValue(value: String) {
        this.nameError = value
    }

    private fun checkName(value: String) {
        if (value.isBlank())
            this.nameError = "Name should not be blank"
        else
            this.nameError = ""
    }

    var surname by mutableStateOf("Bianchi")
        private set

    fun setSurnameValue(value: String) {
        this.surname = value
    }

    var surnameError by mutableStateOf("")
        private set

    fun setSurnameErrorValue(value: String) {
        this.surnameError = value
    }

    private fun checkSurname(value: String) {
        if (value.isBlank())
            this.surnameError = "Surname should not be blank"
        else
            this.surnameError = ""
    }

    var email by mutableStateOf("carlo.bianchi@email.com")
        private set

    fun setEmailValue(value: String) {
        this.email = value
    }

    var emailError by mutableStateOf("")
        private set

    fun setEmailErrorValue(value: String) {
        this.emailError = value
    }

    private fun checkEmail(value: String) {
        val regex = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}".toRegex()
        if (!value.matches(regex))
            this.emailError = "Invalid mail"
        else
            this.emailError = ""
    }

    var telephone by mutableStateOf("3333333333")
        private set

    fun setTelephoneValue(value: String) {
        this.telephone = value
    }

    var telephoneError by mutableStateOf("")
        private set

    fun setTelephoneErrorValue(value: String) {
        this.telephoneError = value
    }

    private fun checkTelephone(value: String) {
        val regexWithoutPrefix = "[0-9]{10}".toRegex()
        val regexWithPrefix = "\\+[0-9]{2}[0-9]{10}".toRegex()
        if (!value.matches(regexWithPrefix) && !value.matches(regexWithoutPrefix))
            this.telephoneError = "Invalid phone number"
        else
            this.telephoneError = ""
    }

    var description by mutableStateOf("sono carlo")
        private set

    fun setDescriptionValue(value: String) {
        this.description = value
    }

    var descriptionError by mutableStateOf("")
        private set

    fun setDescriptionErrorValue(value: String) {
        this.descriptionError = value
    }

    private fun checkDescription(value: String) {
        if (value.isBlank())
            this.descriptionError = "Description should not be blank"
        else
            this.descriptionError = ""
    }

    private val _reviews = MutableLiveData<List<String>>()
    val reviews: LiveData<List<String>> = _reviews

    init {
        // Inizializza la lista di recensioni con alcuni valori predefiniti
        _reviews.value = mutableListOf(
            "Very professional, hoping to work with you again!",
            "Nice person and good worker, see you soon."
        )
    }

    var reviewError by mutableStateOf(false)

    // Funzione per aggiungere una recensione alla lista
    fun addNewReview(person: PersonModel, review: String) {

        val newReview = ReviewModel(
            id = UUID.randomUUID().toString(),
            personId = person.id,
            value = review
        )
        viewModelScope.launch {
            model.addReview(newReview).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "Review added successfully")
                    addReview = false
                } else {
                    Log.w(ContentValues.TAG, "Error adding review")
                    addReview = false
                }
            }
        }
    }

    fun validate(person: PersonModel) {
        checkEmail(this.email)
        checkLocation(this.location)
        checkName(this.name)
        checkSurname(this.surname)
        checkTelephone(this.telephone)
        checkNickName(this.nickName)
        checkDescription(this.description)
        if (
            this.emailError.isNotBlank()
            || this.locationError.isNotBlank()
            || this.nameError.isNotBlank()
            || this.nickNameError.isNotBlank()
            || this.surnameError.isNotBlank()
            || this.telephoneError.isNotBlank()
            || this.descriptionError.isNotBlank()
        )
            this.ly = Layouts.Edit
        else
            updatePerson(person)
    }

    fun updatePerson(person: PersonModel) {

        val personUpdated = PersonModel(
            person.id,
            nickName = nickName,
            name = name,
            surname = surname,
            email = email,
            description = description,
            telephone = telephone,
            color = person.color,
            image = person.image,
            location = location
        )
        viewModelScope.launch {
            model.updatePerson(personUpdated).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "Person updated successfully")
                    ly = Layouts.Default
                } else {
                    Log.w(ContentValues.TAG, "Error updating task")
                }
            }
        }
    }

}

@Composable
fun EditButtonProfile(vm: ProfileViewModel) {
    val me by vm.me.collectAsState()

    if (vm.ly == Layouts.Edit) {
        Icon(painter = painterResource(id = R.drawable.person_edit_black),
            contentDescription = "edit",
            tint = Color.Blue,
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable {
                    vm.validate(me)
                })
    } else if (vm.ly == Layouts.Default) {
        Icon(painter = painterResource(id = R.drawable.person_edit_black),
            contentDescription = "edit",
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable {
                    vm.edit()
                })
    }
}

@Composable
fun BackProfileHandler(onBackPressed: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val dispatcher = LocalOnBackPressedDispatcherOwner.current

    DisposableEffect(lifecycleOwner, view, dispatcher) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                onBackPressed()
            }
        }
        if (dispatcher != null) {
            dispatcher.onBackPressedDispatcher.addCallback(lifecycleOwner, callback)
        }
        onDispose {
            callback.remove()
        }
    }
}

//@Preview
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun UserProfileScreen(
    vm: ProfileViewModel = viewModel(factory = Factory(LocalContext.current)),
    profileId: String = "1",
    signOut: () -> Unit,
    firebaseAuth: FirebaseAuth,
    signInLauncher: ActivityResultLauncher<Intent>,
    googleSignInManager: GoogleSignInManager,
) {

    if (
        googleSignInManager
            .firebaseAuth
            .currentUser == null
    )
        LoginScreen(
            onGoogleSignInClick = {
                signInLauncher.launch(googleSignInManager.signInIntent)
            },
            firebaseAuth = googleSignInManager.firebaseAuth,
            signInLauncher = signInLauncher,
            googleSignInManager = googleSignInManager
        )
    else {
        val allTeamPeople by vm.teamPeople.collectAsState(listOf())
        val allPeople by vm.people.collectAsState(listOf())
        val allTaskAssignees by vm.tasksAssignees.collectAsState(listOf())
        val allReviews by vm.allReviews.collectAsState(listOf())
        val allTeams by vm.allTeams.collectAsState(listOf())
        val allTasks by vm.allTasks.collectAsState(listOf())
        val myTeams =
            if (allTeamPeople.isNotEmpty()) allTeamPeople.filter { it.personId == profileId } else listOf()
        val myProfile =
            if (allPeople.isNotEmpty() && allPeople.firstOrNull { it.id == profileId } != null) allPeople.first { it.id == profileId } else PersonModel()
        val myTasks =
            if (allTaskAssignees.isNotEmpty()) allTaskAssignees.filter { it.personId == profileId } else listOf()
        val myReviews =
            if (allReviews.isNotEmpty()) allReviews.filter { it.personId == profileId } else listOf()
        val tasksDetails = if (allTasks.isNotEmpty()) allTasks.filter {
            myTasks.map { it.taskId }.contains(it.id)
        } else listOf()




        if ((vm.ly == Layouts.Edit || vm.ly == Layouts.Camera) && myProfile.id != "")
            BackProfileHandler {
                vm.validate(myProfile)
            }
        when (vm.ly) {

            Layouts.Camera -> CameraPreviewScreen(vm)
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    //TopBar(vm)
                    Divider(
                        color = Color.LightGray,
                        thickness = 2.dp,
                        modifier = Modifier.fillMaxWidth(1f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BoxWithConstraints(
                        modifier = Modifier.weight(1f)
                    ) {
                        val isScreenWide =
                            maxWidth > maxHeight // Verifica se lo schermo è in modalità orizzontale

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = if (isScreenWide) Alignment.CenterStart else Alignment.TopCenter
                        ) {
                            if (isScreenWide) {
                                RowLayout(
                                    vm,
                                    myTeams,
                                    myProfile,
                                    myTasks,
                                    myReviews,
                                    allTeams,
                                    tasksDetails,
                                    signOut
                                )
                            } else {
                                ColumnLayout(
                                    vm,
                                    myTeams,
                                    myProfile,
                                    myTasks,
                                    myReviews,
                                    allTeams,
                                    tasksDetails,
                                    signOut
                                )
                            }
                        }
                    }
                }
            }
        }
    }

}

@Composable
fun RowLayout(
    vm: ProfileViewModel,
    myTeams: List<TeamPersonModel>,
    myProfile: PersonModel,
    myTasks: List<TaskPersonModel>,
    myReviews: List<ReviewModel>,
    allTeams: List<TeamModel>,
    taskDetails: List<TaskModel>,
    signOut: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(16.dp))
        if(vm.ly==Layouts.Default) ProfileImage( Modifier.weight(1/3f), myProfile) else ImageEdit(vm, Modifier.weight(1/3f), myProfile)

        Spacer(modifier = Modifier.width(16.dp))
        if (vm.ly == Layouts.Default) ProfileDisplay(
            Modifier.weight(2 / 3f),
            vm,
            myTeams,
            myProfile,
            myTasks,
            myReviews,
            allTeams,
            taskDetails,
            signOut
        ) else ProfileEdit(Modifier.weight(2 / 3f), vm, myTeams, myProfile, myTasks)
        Spacer(modifier = Modifier.width(16.dp))

    }
}

@Composable
fun ColumnLayout(
    vm: ProfileViewModel,
    myTeams: List<TeamPersonModel>,
    myProfile: PersonModel,
    myTasks: List<TaskPersonModel>,
    myReviews: List<ReviewModel>,
    allTeams: List<TeamModel>,
    taskDetails: List<TaskModel>,
    signOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (vm.ly == Layouts.Default) ProfileImage(
            Modifier.weight(1 / 3f),
            myProfile
        ) else ImageEdit(vm, Modifier.weight(1 / 3f), myProfile)
        if (vm.ly == Layouts.Default) ProfileDisplay(
            Modifier.weight(2 / 3f),
            vm,
            myTeams,
            myProfile,
            myTasks,
            myReviews,
            allTeams,
            taskDetails,
            signOut
        ) else ProfileEdit(Modifier.weight(2 / 3f), vm, myTeams, myProfile, myTasks)
    }
}


@Composable
fun ProfileDisplay(
    modifier: Modifier,
    vm: ProfileViewModel,
    myTeams: List<TeamPersonModel>,
    myProfile: PersonModel = PersonModel(),
    myTasks: List<TaskPersonModel>,
    myReviews: List<ReviewModel>,
    allTeams: List<TeamModel>,
    taskDetails: List<TaskModel>,
    signOut: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var scrollToPosition by remember { mutableStateOf(0F) }
    var review by remember { mutableStateOf("") }
    val me by vm.me.collectAsState()

    Column(
        modifier
            .fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = myProfile.nickName, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text(text = myProfile.location, fontWeight = FontWeight.SemiBold)
        }
        Column(
            modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            signOut()
                            vm.setLogoutUUIDValue()
                        },
//                        colors = ButtonDefaults.buttonColors(Color.White),
                    ) {
                        Text(
                            text = "Logout",
//                            color = Color.Red
                        )
                    }
                    RatingBar(rating = vm.avgRating)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Blue)
                    .size(144.dp, 84.dp),
                    onClick = {
                        coroutineScope.launch {
                            scrollState.animateScrollTo(scrollToPosition.roundToInt())
                        }
                    }
                ) {
                    Column {
                        Text(
                            text = "Teams",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp),
                                contentDescription = "Joined teams"
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "+${myTeams.size}",
                                color = Color.White,
                                style = MaterialTheme.typography.displaySmall
                            )
                        }
                    }
                }
                Spacer(Modifier.width(24.dp))
                TextButton(modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Blue)
                    .size(144.dp, 84.dp),
                    onClick = {
                        coroutineScope.launch {
                            scrollState.animateScrollTo(scrollToPosition.roundToInt())
                        }
                    }
                ) {
                    Column {
                        Text(
                            text = "Tasks",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp),
                                contentDescription = "Completed Tasks"
                            )
                            Spacer(Modifier.width(8.dp))

                            Text(
                                text = "+${myTasks.count { it2 -> taskDetails.firstOrNull({ it.id == it2.taskId })?.status == TeamManagementModel.TaskState.Done }}",
                                color = Color.White,
                                style = MaterialTheme.typography.displaySmall
                            )

                        }
                    }
                }
            }
            Divider(
                color = Color.Blue,
                thickness = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Anagrafic",
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = myProfile.name + " " + myProfile.surname,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Default.Person, modifier = Modifier
                        .padding(start = 16.dp), contentDescription = "Person"
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Contacts",
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = myProfile.email, fontWeight = FontWeight.SemiBold)
                Icon(
                    imageVector = Icons.Default.Email, modifier = Modifier
                        .padding(start = 16.dp), contentDescription = "Email"
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = myProfile.telephone, fontWeight = FontWeight.SemiBold)
                Icon(
                    imageVector = Icons.Default.Phone, modifier = Modifier
                        .padding(start = 16.dp), contentDescription = "Phone"
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tags",
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = myProfile.description, fontWeight = FontWeight.SemiBold)
                Icon(
                    imageVector = Icons.Default.Description, modifier = Modifier
                        .padding(start = 16.dp), contentDescription = "Phone"
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Analytics",
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    scrollToPosition = coordinates.positionInRoot().y
                },
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (myTeams.size != 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Teams",
                        modifier = Modifier.weight(1 / 6f),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        //textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = "Role",
                        modifier = Modifier.weight(2 / 6f),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        //textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tasks",
                        modifier = Modifier.weight(1 / 6f),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        //textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Rating",
                        modifier = Modifier.weight(2 / 6f),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        //textDecoration = TextDecoration.Underline,
                        textAlign = TextAlign.End
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                myTeams.forEachIndexed { index, team ->
                    allTeams.firstOrNull({ it.id == team.teamId })?.let {
                        val color: Long
                        color = if (index % 2 == 0)
                            0xFFBDBDBD
                        else
                            0xFFFAFAFA
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(color)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = it.name,
                                modifier = Modifier.weight(1 / 6f),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = team.role,
                                modifier = Modifier.weight(2 / 6f),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${myTasks.count { it2 -> taskDetails.firstOrNull({ it.id == it2.taskId })?.teamId == team.teamId }}",
                                modifier = Modifier.weight(1 / 6f),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Box(
                                modifier = Modifier.weight(2 / 6f),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                RatingBar(
                                    modifier = Modifier.height(19.dp),
                                    rating = 4.5f,
                                    starsColor = Color.Black
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            } else {
                Text(
                    text = "No team joined.",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Joined Teams:",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    textDecoration = TextDecoration.Underline
                )
                Text(
                    text = " ${myTeams.size}",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Completed Tasks:",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    textDecoration = TextDecoration.Underline
                )
                Text(
                    text = " ${myTasks.count { it2 -> taskDetails.firstOrNull({ it.id == it2.taskId })?.status == TeamManagementModel.TaskState.Done }}",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reviews",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Start
                )
//                Spacer(Modifier.width(8.dp))
//                Icon(imageVector = Icons.Default.Add,
//                    contentDescription = "Add review",
//                    Modifier.clickable { vm.addReview = true })
            }
            if (vm.addReview) {
                Dialog(onDismissRequest = { vm.addReview = false }) {
                    Surface(shape = MaterialTheme.shapes.medium) {
                        Column {
                            Column(Modifier.padding(24.dp)) {
                                Text(
                                    text = "Anonymous Review",
                                    style = TextStyle(
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = "Give your feedback about ${myProfile.nickName}, your opinion is important!",
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.size(16.dp))
                                TextField(
                                    value = review,
                                    onValueChange = { review = it },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = if (vm.reviewError) MaterialTheme.colorScheme.error else Color.Gray,
                                        unfocusedPlaceholderColor = if (vm.reviewError) MaterialTheme.colorScheme.error else Color.Gray,
                                        focusedPlaceholderColor = if (vm.reviewError) MaterialTheme.colorScheme.error else Color.Gray,
                                        focusedBorderColor = if (vm.reviewError) MaterialTheme.colorScheme.error else Color.Gray
                                    ),
                                    modifier = Modifier
                                        .height(160.dp)
                                        .verticalScroll(rememberScrollState()),
                                    placeholder = { Text(text = if (vm.reviewError) "This field should not be blank" else "Write here") }
                                )
                                Spacer(Modifier.size(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        8.dp,
                                        Alignment.End
                                    )
                                ) {
                                    Button(colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFEA4335)
                                    ),
                                        onClick = {
                                            review = ""
                                            vm.addReview = false
                                        }) {
                                        Text("Cancel")
                                    }
                                    Button(colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF34A853)
                                    ),
                                        onClick = {
                                            vm.addNewReview(myProfile, review)
                                            review = ""
                                        }) {
                                        Text("Save")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (myReviews.isNotEmpty())
                myReviews.forEachIndexed { index, review ->
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                    ) {
//                        Text(
//                            text = "${index + 1}. " + review.value,
//                            fontWeight = FontWeight.SemiBold
//                        )
                        Text(
                            text = "${index + 1}. ${review.value}",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            else
                Text(
                    text = "No reviews.",
                    fontWeight = FontWeight.SemiBold,
                    color = Color.LightGray
                )
            if (me.id != myProfile.id) TextButton(onClick = {
                vm.addReview = true; vm.reviewError = false
            }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add review",
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(text = "Add an anonymous review")
                }
            }
        }
    }
}


@Composable
fun ProfileEdit(
    modifier: Modifier,
    vm: ProfileViewModel = viewModel(),
    myTeams: List<TeamPersonModel>,
    myProfile: PersonModel = PersonModel(),
    myTasks: List<TaskPersonModel>
) {

    val me by vm.me.collectAsState()

    if (vm.isEditing == false) {
        vm.setNameValue(me.name)
        vm.setSurnameValue(me.surname)
        vm.setNickNameValue(me.nickName)
        vm.setDescriptionValue(me.description)
        vm.setEmailValue(me.email)
        vm.setTelephoneValue(me.telephone)
        vm.setLocationValue(me.location)
        vm.isEditing = true
    }

    Column(
        modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        OutlinedTextField(
            value = vm.nickName,
            onValueChange = { vm.setNickNameValue(it) },
            label = {
                Text(
                    text = "Nickname",
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.EmojiPeople,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.nickNameError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.nickNameError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.nickNameError.isNotBlank()) {
            Text(text = vm.nickNameError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.location,
            onValueChange = { vm.setLocationValue(it) },
            label = {
                Text(
                    text = "Location"
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.LocationCity,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.locationError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.locationError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.locationError.isNotBlank()) {
            Text(text = vm.locationError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.name,
            onValueChange = { vm.setNameValue(it) },
            label = {
                Text(
                    text = "Name"
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.nameError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.nameError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.nameError.isNotBlank()) {
            Text(text = vm.nameError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.surname,
            onValueChange = { vm.setSurnameValue(it) },
            label = {
                Text(
                    text = "Surname"
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.surnameError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.surnameError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.surnameError.isNotBlank()) {
            Text(text = vm.surnameError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.email,
            onValueChange = { vm.setEmailValue(it) },
            label = {
                Text(
                    text = "E-mail"
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.emailError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.emailError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.emailError.isNotBlank()) {
            Text(text = vm.emailError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.telephone,
            onValueChange = { vm.setTelephoneValue(it) },
            label = {
                Text(
                    text = "Telephone"
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.telephoneError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.telephoneError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.telephoneError.isNotBlank()) {
            Text(text = vm.telephoneError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.description,
            onValueChange = { vm.setDescriptionValue(it) },
            label = {
                Text(
                    text = "Description"
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Remove"
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.descriptionError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.descriptionError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
            )
        )
        if (vm.descriptionError.isNotBlank()) {
            Text(text = vm.descriptionError, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

}


@Composable
fun ProfileInitials( modifier: Modifier, myProfile: PersonModel){

    val initials = extractInitials(myProfile.name + " " + myProfile.surname)
    var textSize by remember { mutableStateOf(16.sp) }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .onSizeChanged { size ->
                val minSize = size.width.coerceAtMost(size.height)
                textSize = (minSize / 6).sp
            }
            .background(color = if (myProfile.color!="")colorFromHex(myProfile.color) else Color(0xFFDB4437)),
        contentAlignment = Alignment.Center,

    ) {
        Text(
            text = initials,
            style = TextStyle(fontSize = textSize),
            textAlign = TextAlign.Center,
            color = Color.White
        )
    }
}


@SuppressLint("ResourceType")
@Composable
fun ProfileImage( modifier: Modifier, myProfile: PersonModel) {
    val painter =
        rememberAsyncImagePainter(
            ImageRequest.Builder(LocalContext.current).data(data = myProfile.image).apply(block = fun ImageRequest.Builder.() {
                crossfade(true)
            }).build()
        )
    if (myProfile.image != "") {
        Box(modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = "Profile Image",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop,
            )
        }
    }
    else {
        ProfileInitials( modifier, myProfile)
    }
}

@Composable
fun ImageEdit(vm: ProfileViewModel = viewModel(), modifier: Modifier, myProfile: PersonModel) {
    Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.BottomEnd){
        ProfileImage(modifier, myProfile)
        BottomSheetMenu(vm)
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun BottomSheetMenu(vm: ProfileViewModel = viewModel()) {
    val me by  vm.me.collectAsState()
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    // Camera permission state, if granted or not
    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    ) { isGranted: Boolean ->
        if (isGranted) {
            vm.camera()
        }
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        vm.setImage(uri, me)
    }
    Box() {
        Icon(
            imageVector = Icons.Default.CameraAlt,
            contentDescription = "Camera",
            tint = Color.Black,
            modifier = Modifier
                .size(32.dp)
                .clickable {
                    showBottomSheet = !showBottomSheet
                }
        )
    }
    // BottomSheet content
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
            },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (cameraPermissionState.status.isGranted) {
                            println("QUIIII")
                            vm.camera()
                        } else {
                            println("QUIIIIDje " + cameraPermissionState.status)
                            cameraPermissionState.launchPermissionRequest()
                        }
                    }) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera",
                        tint = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Take a picture", color = Color.DarkGray)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        launcher.launch("image/*")
                    }) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Gallery",
                        tint = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Select From Gallery", color = Color.DarkGray)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (me.image != "") {
                            vm.setImageNull(me)
                            vm.setColorProfileValue()
                        }
                    }) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Remove")
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Remove Image", color = Color.DarkGray)
                }
                Spacer(modifier = Modifier.height(56.dp))
            }
        }
    }
}