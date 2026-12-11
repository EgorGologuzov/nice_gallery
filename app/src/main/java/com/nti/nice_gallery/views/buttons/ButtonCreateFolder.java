package com.nti.nice_gallery.views.buttons;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.data.IManagerOfFiles;
import com.nti.nice_gallery.data.ManagerOfFiles;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfNotifications;

import java.util.Objects;
import java.util.function.Consumer;

public class ButtonCreateFolder extends ButtonBase {

    private String basePath = "/storage/emulated/0";

    private IManagerOfFiles managerOfFiles;
    private ManagerOfDialogs managerOfDialogs;
    private ManagerOfNotifications managerOfNotifications;

    private Consumer<ButtonCreateFolder> onOperationFinishListener;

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
        managerOfNotifications = new ManagerOfNotifications(getContext());
        setImageResource(R.drawable.baseline_add_24);
        setOnClickListener(v -> onClick());
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
        int visibility = Objects.equals(basePath, ManagerOfFiles.PATH_ROOT) ? View.GONE : View.VISIBLE;
        setVisibility(visibility);
    }

    public void setOnOperationFinishListener(Consumer<ButtonCreateFolder> l) {
        onOperationFinishListener = l;
    }

    private void onClick() {
        Consumer<String> onPathChosen = path -> {
            try {
                managerOfFiles.createFolder(path);
                managerOfNotifications.showToast(R.string.toast_folder_created_success);
            } catch (Exception e) {
                managerOfNotifications.showToast(e.getMessage());
            }

            if (onOperationFinishListener != null) {
                onOperationFinishListener.accept(this);
            }
        };

        managerOfDialogs.showChoicePath(R.string.dialog_title_folder_creation, basePath, onPathChosen, null);
    }
}
