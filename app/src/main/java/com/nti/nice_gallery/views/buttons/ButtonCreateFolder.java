package com.nti.nice_gallery.views.buttons;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.data.IManagerOfFiles;
import com.nti.nice_gallery.data.ManagerOfFiles;
import com.nti.nice_gallery.models.ModelFilesActionRequest;
import com.nti.nice_gallery.models.ModelFilesActionResponse;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfThreads;
import com.nti.nice_gallery.utils.ReadOnlyList;

import java.util.Objects;
import java.util.function.Consumer;

public class ButtonCreateFolder extends ButtonBase {

    private String basePath = "/storage/emulated/0";
    private ModelFilesActionRequest request;

    private IManagerOfFiles managerOfFiles;
    private ManagerOfDialogs managerOfDialogs;

    public ButtonCreateFolder(Context context) {
        super(context);
        init();
    }

    public ButtonCreateFolder(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ButtonCreateFolder(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        managerOfFiles = new ManagerOfFiles(getContext());
        managerOfDialogs = new ManagerOfDialogs(getContext());
        setImageResource(R.drawable.baseline_add_24);
        setOnClickListener(v -> onClick());
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
        int visibility = Objects.equals(basePath, ManagerOfFiles.PATH_ROOT) ? View.GONE : View.VISIBLE;
        setVisibility(visibility);
    }

    private void onClick() {

        Runnable onActionConfirm = () -> {
            managerOfFiles.executeAction(request);
        };

        Consumer<String> onPathChosen = path -> {
            request = new ModelFilesActionRequest(
                    ModelFilesActionRequest.FilesAction.CreateFolder,
                    null,
                    path,
                    null
            );

            managerOfDialogs.showActionConfirm(request, onActionConfirm, null);
        };

        managerOfDialogs.showChoicePath(basePath, onPathChosen, null);
    }
}
