package com.nti.nice_gallery.views.buttons;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.data.IManagerOfFiles;
import com.nti.nice_gallery.data.ManagerOfFiles;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfNotifications;

import java.io.File;
import java.util.Objects;
import java.util.function.Consumer;

public class ButtonRenameFolder extends ButtonBase {

    private String basePath;
    private String newPath;

    private IManagerOfFiles managerOfFiles;
    private ManagerOfDialogs managerOfDialogs;
    private ManagerOfNotifications managerOfNotifications;

    private Consumer<ButtonRenameFolder> onOperationFinishListener;

    public ButtonRenameFolder(Context context) {
        super(context);
        init();
    }

    public ButtonRenameFolder(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ButtonRenameFolder(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        managerOfFiles = new ManagerOfFiles(getContext());
        managerOfDialogs = new ManagerOfDialogs(getContext());
        managerOfNotifications = new ManagerOfNotifications(getContext());
        setImageResource(R.drawable.baseline_edit_24);
        setOnClickListener(v -> onClick());
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
        this.newPath = null;
        int visibility = Objects.equals(basePath, ManagerOfFiles.PATH_ROOT) ? View.GONE : View.VISIBLE;
        setVisibility(visibility);
    }

    public String getNewPath() {
        return newPath;
    }

    public void setOnOperationFinishListener(Consumer<ButtonRenameFolder> l) {
        onOperationFinishListener = l;
    }

    private void onClick() {
        if (basePath == null || basePath.isEmpty()) return;

        File currentFolder = new File(basePath);

        Consumer<String> onNameEntered = newName -> {
            newName = newName == null ? "" : newName;
            newName = newName.replace("/", "");
            if (newName.isEmpty()) return;

            try {
                newPath = managerOfFiles.renameFolder(basePath, newName);
                managerOfNotifications.showToast(R.string.toast_folder_renamed_success);
            } catch (Exception e) {
                managerOfNotifications.showToast(e.getMessage());
            }

            if (onOperationFinishListener != null) {
                onOperationFinishListener.accept(this);
            }
        };

        managerOfDialogs.showPrompt(R.string.dialog_title_folder_rename, currentFolder.getName(), onNameEntered, null);
    }
}
