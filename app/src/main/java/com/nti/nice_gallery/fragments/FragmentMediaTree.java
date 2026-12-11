package com.nti.nice_gallery.fragments;

import android.os.Bundle;

import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.activities.ActivityMain;
import com.nti.nice_gallery.activities.ActivityMediaView;
import com.nti.nice_gallery.data.Domain;
import com.nti.nice_gallery.data.IManagerOfFiles;
import com.nti.nice_gallery.data.IManagerOfSettings;
import com.nti.nice_gallery.data.ManagerOfFiles;
import com.nti.nice_gallery.models.ModelFilters;
import com.nti.nice_gallery.models.ModelGetFilesRequest;
import com.nti.nice_gallery.models.ModelGetFilesResponse;
import com.nti.nice_gallery.models.ModelMediaFile;
import com.nti.nice_gallery.models.ModelScanParams;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfNavigation;
import com.nti.nice_gallery.utils.ManagerOfThreads;
import com.nti.nice_gallery.views.ViewActionBar;
import com.nti.nice_gallery.views.ViewMediaGrid;
import com.nti.nice_gallery.views.buttons.ButtonCancel;
import com.nti.nice_gallery.views.buttons.ButtonChoiceFilters;
import com.nti.nice_gallery.views.buttons.ButtonChoiceGridVariant;
import com.nti.nice_gallery.views.buttons.ButtonChoiceSortVariant;
import com.nti.nice_gallery.views.buttons.ButtonCopyFiles;
import com.nti.nice_gallery.views.buttons.ButtonCreateFolder;
import com.nti.nice_gallery.views.buttons.ButtonDeleteFiles;
import com.nti.nice_gallery.views.buttons.ButtonFastNavigation;
import com.nti.nice_gallery.views.buttons.ButtonPathsStack;
import com.nti.nice_gallery.views.buttons.ButtonRefresh;
import com.nti.nice_gallery.views.buttons.ButtonRenameFolder;
import com.nti.nice_gallery.views.buttons.ButtonReplaceFiles;
import com.nti.nice_gallery.views.buttons.ButtonScanningReport;
import com.nti.nice_gallery.views.buttons.ButtonSelectAll;
import com.nti.nice_gallery.views.grid_items.GridItemBase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class FragmentMediaTree extends Fragment {

    private static final String LOG_TAG = "FragmentMediaTree";

    private static ArrayList<String> pathStack;
    private static boolean isSelectedMode = false;
    private static HashMap<String, ModelMediaFile> selectedFiles;
    private static boolean isBusy = false;
    private static String statusInfo = null;

    private ModelGetFilesRequest request;
    private ModelGetFilesResponse response;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_media_tree, container, false);

        ActivityMain activityMain = (ActivityMain) getActivity();

        ViewMediaGrid viewMediaGrid = view.findViewById(R.id.viewMediaGrid);
        ViewActionBar viewActionBar = view.findViewById(R.id.viewActionBar);
        ButtonPathsStack buttonPathsStack = view.findViewById(R.id.buttonPathStack);
        ButtonChoiceGridVariant buttonGridVariant = view.findViewById(R.id.buttonGridVariant);
        ButtonChoiceSortVariant buttonSortVariant = view.findViewById(R.id.buttonSortVariant);
        ButtonChoiceFilters buttonFilters = view.findViewById(R.id.buttonFilters);
        ButtonRefresh buttonRefresh = view.findViewById(R.id.buttonRefresh);
        ButtonScanningReport buttonScanningReport = view.findViewById(R.id.buttonScanningReport);
        ButtonCreateFolder buttonCreateFolder = view.findViewById(R.id.buttonCreateFolder);
        ButtonRenameFolder buttonRenameFolder = view.findViewById(R.id.buttonRenameFolder);
        ButtonFastNavigation buttonFastNavigation = view.findViewById(R.id.buttonFastNavigation);
        ButtonSelectAll buttonSelectAll = view.findViewById(R.id.buttonSelectAll);
        ButtonReplaceFiles buttonReplaceFiles = view.findViewById(R.id.buttonReplaceFiles);
        ButtonCopyFiles buttonCopyFiles = view.findViewById(R.id.buttonCopyFiles);
        ButtonDeleteFiles buttonDeleteFiles = view.findViewById(R.id.buttonDeleteFiles);
        ButtonCancel buttonCancel = view.findViewById(R.id.buttonCancel);
        TextView textStatusInfo = view.findViewById(R.id.textStatusInfo);

        IManagerOfFiles managerOfFiles = Domain.getManagerOfFiles(getContext());
        ManagerOfThreads managerOfThreads = new ManagerOfThreads(getContext());
        ManagerOfDialogs managerOfDialogs = new ManagerOfDialogs(getContext());
        ManagerOfNavigation managerOfNavigation = new ManagerOfNavigation(getContext());
        IManagerOfSettings managerOfSettings = Domain.getManagerOfSettings(getContext());

        if (pathStack == null) {
            pathStack = new ArrayList<>();
            pathStack.add(ManagerOfFiles.PATH_ROOT);
        }

        if (selectedFiles == null) {
            selectedFiles = new HashMap<>();
        }

        Supplier<ModelGetFilesRequest> buildRequest = () -> {
            boolean foldersFirst = true;

            ModelGetFilesRequest.SortVariant sortVariant = managerOfSettings.getSortVariant();
            ModelScanParams scanParams = managerOfSettings.getScanParams();
            ModelFilters filters = managerOfSettings.getFilters();
            String path = pathStack.get(pathStack.size() - 1);

            return new ModelGetFilesRequest(
                    path,
                    scanParams,
                    filters,
                    sortVariant,
                    foldersFirst
            );
        };

        request = buildRequest.get();

        Consumer<ModelGetFilesRequest.SortVariant> updateRequestSortVariant = newSortVariant -> {
            if (request == null) {
                return;
            }

            request = new ModelGetFilesRequest(
                    request.path,
                    request.scanParams,
                    request.filters,
                    newSortVariant,
                    request.foldersFirst
            );
        };

        Runnable onStatusInfoChanged = () -> {
            if (statusInfo != null) {
                textStatusInfo.setText(statusInfo);
            }
        };

        Runnable refreshFilesList = () -> {
            request = buildRequest.get();
            viewMediaGrid.setScanInProgress(true);
            managerOfFiles.getFilesAsync(request, response -> {
                managerOfThreads.runOnUiThread(() -> {
                    FragmentMediaTree.this.response = response;
                    buttonScanningReport.setSource(response);
                    if (response.error == null) {
                        viewMediaGrid.setMediaFiles(response.files);
                        viewMediaGrid.setScanInProgress(false);
                        buttonSelectAll.setAllFiles(response.files);
                    } else {
                        viewMediaGrid.setScanInProgress(false);
                        managerOfDialogs.showInfo(R.string.dialog_title_something_wrong, R.string.message_error_scanning_failed);
                        Log.e(LOG_TAG + "-260908-1", "", response.error);
                    }
                });
            });
        };

        Consumer<GridItemBase> onGridItemClick = item -> {
            ModelMediaFile file = item.getModel();

            if (file.isDirectory) {
                buttonPathsStack.addTopItem(item.getModel().path);
            }

            if (file.isFile) {
                ActivityMediaView.Payload payload = new ActivityMediaView.Payload(
                        response,
                        file
                );

                managerOfNavigation.navigate(ActivityMediaView.class, payload);
            }
        };

        Runnable onSelectedModeChange = () -> {
            int commonButtonsVisibility = isSelectedMode ? View.GONE : View.VISIBLE;
            int selectedModeButtonsVisibility = isSelectedMode ? View.VISIBLE : View.GONE;

            buttonPathsStack.setVisibility(commonButtonsVisibility);
            buttonGridVariant.setVisibility(commonButtonsVisibility);
            buttonSortVariant.setVisibility(commonButtonsVisibility);
            buttonFilters.setVisibility(commonButtonsVisibility);
            buttonRefresh.setVisibility(commonButtonsVisibility);
            buttonScanningReport.setVisibility(commonButtonsVisibility);
            buttonFastNavigation.setVisibility(commonButtonsVisibility);
            buttonCreateFolder.setVisibility(commonButtonsVisibility);
            buttonRenameFolder.setVisibility(commonButtonsVisibility);

            buttonSelectAll.setVisibility(selectedModeButtonsVisibility);
            buttonReplaceFiles.setVisibility(selectedModeButtonsVisibility);
            buttonCopyFiles.setVisibility(selectedModeButtonsVisibility);
            buttonDeleteFiles.setVisibility(selectedModeButtonsVisibility);
            buttonCancel.setVisibility(selectedModeButtonsVisibility);
        };

        Consumer<ViewMediaGrid> onGridSelectedModeChanged = v -> {
            isSelectedMode = v.getSelectedMode();
            selectedFiles = v.getSelectedFiles();
            onSelectedModeChange.run();
        };

        Runnable cancelSelectedMode = () -> {
            isSelectedMode = false;
            onSelectedModeChange.run();
            viewMediaGrid.setSelectedMode(isSelectedMode);
            buttonSelectAll.setChecked(false);
        };

        Runnable onSelectedFilesChanged = () -> {
            viewMediaGrid.setSelectedFiles(selectedFiles);
        };

        Consumer<ActivityMain> onBackButtonPressed = a -> {
            if (!isSelectedMode) {
                buttonPathsStack.removeTopItem();
            } else {
                cancelSelectedMode.run();
            }
        };

        Runnable onIsBusyChanged = () -> {
            if (isBusy) {
                viewActionBar.setIsEnabled(false);
                statusInfo = tryGetString(R.string.message_request_handling);
                onStatusInfoChanged.run();
            } else {
                viewActionBar.setIsEnabled(true);
                statusInfo = buttonPathsStack.getTopPath();
                onStatusInfoChanged.run();
            }
        };

        Consumer<ViewMediaGrid> onViewMediaGridStateChangeListener = v -> {
            boolean currentIsBusy = isBusy;
            isBusy = v.getScanInProgress();
            if (currentIsBusy != isBusy) {
                onIsBusyChanged.run();
            }
        };

        Consumer<ButtonPathsStack> onCurrentPathChange = btn -> {
            refreshFilesList.run();
            String currentPath = buttonPathsStack.getTopPath();
            buttonCreateFolder.setBasePath(currentPath);
            buttonRenameFolder.setBasePath(currentPath);
            buttonReplaceFiles.setBasePath(currentPath);
            buttonCopyFiles.setBasePath(currentPath);
            buttonFastNavigation.setBasePath(currentPath);
        };

        Consumer<ButtonChoiceGridVariant> onGridVariantChange = btn -> {
            viewMediaGrid.setGridVariant(btn.getSelectedVariant());
        };

        Consumer<ButtonChoiceSortVariant> onSortVariantChange = btn -> {
            updateRequestSortVariant.accept(btn.getSelectedVariant());
            refreshFilesList.run();
        };

        Consumer<ButtonRenameFolder> onCurrentFolderRenamed = btn -> {
            String newPath = btn.getNewPath();
            if (newPath == null || newPath.isEmpty()) return;
            pathStack.remove(pathStack.size() - 1);
            pathStack.add(newPath);
            refreshFilesList.run();
        };

        activityMain.setBackButtonPressedListener(this, onBackButtonPressed);

        viewMediaGrid.setStateChangeListener(onViewMediaGridStateChangeListener);
        viewMediaGrid.setItemClickListener(onGridItemClick);
        viewMediaGrid.setSelectedModeChangeListener(onGridSelectedModeChanged);

        buttonPathsStack.setTopPathChangeListener(onCurrentPathChange);
        buttonGridVariant.setVariantChangeListener(onGridVariantChange);
        buttonSortVariant.setVariantChangeListener(onSortVariantChange);
        buttonRefresh.setRefreshListener(refreshFilesList);
        buttonFastNavigation.setOnSelectedListener(btn -> buttonPathsStack.addTopItem(btn.getSelectedPath()));

        buttonSelectAll.setSelectedFilesChangedListener(btn -> onSelectedFilesChanged.run());
        buttonCancel.setOnClickListener(btn -> cancelSelectedMode.run());
        buttonCreateFolder.setOnOperationFinishListener(btn -> refreshFilesList.run());
        buttonRenameFolder.setOnOperationFinishListener(onCurrentFolderRenamed);
        buttonReplaceFiles.setOnOperationStartListener(btn -> cancelSelectedMode.run());
        buttonCopyFiles.setOnOperationStartListener(btn -> cancelSelectedMode.run());
        buttonDeleteFiles.setOnOperationStartListener(btn -> cancelSelectedMode.run());

        buttonPathsStack.setPathsStack(pathStack);
        buttonCreateFolder.setBasePath(buttonPathsStack.getTopPath());

        buttonSelectAll.setSelectedFiles(selectedFiles);
        buttonReplaceFiles.setFiles(selectedFiles);
        buttonCopyFiles.setFiles(selectedFiles);
        buttonDeleteFiles.setFiles(selectedFiles);

        viewMediaGrid.setSelectedFiles(selectedFiles);
        viewMediaGrid.setSelectedMode(isSelectedMode);

        onStatusInfoChanged.run();

        return view;
    }

    private String tryGetString(@StringRes int resId, Object... formatArgs) {
        if (isAdded()) {
            return getString(resId, formatArgs);
        }
        return null;
    }
}
