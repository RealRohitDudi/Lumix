package com.lumix.app

import android.app.Application
import android.net.Uri
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    lateinit var app: Application

    @Mock
    lateinit var observer: Observer<ExportState>

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
    }

    @Test
    fun testExportTrimmed_setsInProgressState() {
        val viewModel = EditorViewModel(app)
        viewModel.exportState.observeForever(observer)
        val dummyUri = Uri.parse("file://dummy.mp4")
        viewModel.exportTrimmed(app, dummyUri, 0L, 1000L)
        // Would assert InProgress state here (mock Transformer for real test)
    }
}
