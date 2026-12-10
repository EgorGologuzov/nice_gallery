package com.nti.nice_gallery.views.buttons;

import android.content.Context;
import android.util.AttributeSet;

import com.nti.nice_gallery.R;
import com.nti.nice_gallery.data.IManagerOfFiles;
import com.nti.nice_gallery.data.ManagerOfFiles;
import com.nti.nice_gallery.models.ModelFilesActionRequest;
import com.nti.nice_gallery.models.ModelFilesActionResponse;
import com.nti.nice_gallery.models.ModelMediaFile;
import com.nti.nice_gallery.models.ModelProgress;
import com.nti.nice_gallery.utils.Convert;
import com.nti.nice_gallery.utils.ManagerOfDialogs;
import com.nti.nice_gallery.utils.ManagerOfNotifications;
import com.nti.nice_gallery.utils.ManagerOfThreads;
import com.nti.nice_gallery.utils.ReadOnlyList;

import java.util.HashMap;
import java.util.function.Consumer;

public class ButtonCopyFiles extends ButtonBase {

    private String basePath = "/storage/emulated/0";
    private HashMap<String, ModelMediaFile> files;
    private ModelFilesActionRequest request;

    private ManagerOfDialogs managerOfDialogs;
    private ManagerOfNotifications managerOfNotifications;
    private IManagerOfFiles managerOfFiles;
    private Convert convert;

    private Consumer<ButtonCopyFiles> onOperationStartListener;

    public ButtonCopyFiles(Context context) {
        super(context);
        init();
    }

    public ButtonCopyFiles(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ButtonCopyFiles(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        managerOfDialogs = new ManagerOfDialogs(getContext());
        managerOfNotifications = new ManagerOfNotifications(getContext());
        managerOfFiles = new ManagerOfFiles(getContext());
        convert = new Convert(getContext());
        setImageResource(R.drawable.baseline_content_copy_24);
        setOnClickListener(v -> onClick());
    }

    public void setBasePath(String basePath) {
        this.basePath = basePath;
    }

    public void setFiles(HashMap<String, ModelMediaFile> files) {
        this.files = files;
    }

    public void setOnOperationStartListener(Consumer<ButtonCopyFiles> l) {
        onOperationStartListener = l;
    }

    private void onClick() {
        if (files == null || files.isEmpty()) {
            managerOfNotifications.showToast(R.string.toast_select_files);
            return;
        }

        class RequestParams { String path; ModelFilesActionRequest.DuplicateNamePolicy namePolicy; }
        RequestParams params = new RequestParams();

        Runnable onActionConfirm = () -> {
            managerOfNotifications.showToast(R.string.message_operation_started_in_bg);
            managerOfFiles.executeAction(request);
            if (onOperationStartListener != null) {
                onOperationStartListener.accept(this);
            }
        };

        Runnable buildRequestAndShowConfirm = () -> {
            request = new ModelFilesActionRequest(
                    ModelFilesActionRequest.FilesAction.Copy,
                    new ReadOnlyList<>(files.values()),
                    params.path,
                    params.namePolicy
            );

            managerOfDialogs.showActionConfirm(request, onActionConfirm, null);
        };

        Consumer<Integer> onNamePolicyChosen = policyIndex -> {
            params.namePolicy = convert.indexToEnumValue(ModelFilesActionRequest.DuplicateNamePolicy.class, policyIndex);
            buildRequestAndShowConfirm.run();
        };

        Consumer<String> onPathChosen = path -> {
            params.path = path;

            managerOfDialogs.showChooseOne(
                    R.string.dialog_title_duplicate_name_policy,
                    R.array.enum_duplicate_name_policy,
                    0,
                    onNamePolicyChosen
            );
        };

        managerOfDialogs.showChoicePath(basePath, onPathChosen, null);
    }
}
